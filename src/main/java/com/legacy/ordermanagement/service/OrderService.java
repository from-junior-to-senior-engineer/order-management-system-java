package com.legacy.ordermanagement.service;

import com.legacy.ordermanagement.dto.request.OrderItemRequest;
import com.legacy.ordermanagement.dto.request.OrderRequest;
import com.legacy.ordermanagement.dto.response.OrderResponse;
import com.legacy.ordermanagement.entity.Customer;
import com.legacy.ordermanagement.entity.Order;
import com.legacy.ordermanagement.entity.OrderItem;
import com.legacy.ordermanagement.entity.Product;
import com.legacy.ordermanagement.exception.CustomerNotFoundException;
import com.legacy.ordermanagement.exception.InsufficientStockException;
import com.legacy.ordermanagement.exception.OrderNotFoundException;
import com.legacy.ordermanagement.mapper.OrderMapper;
import com.legacy.ordermanagement.repository.CustomerRepository;
import com.legacy.ordermanagement.repository.OrderRepository;
import com.legacy.ordermanagement.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing orders.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    // Legacy: field injection instead of constructor injection
    @Autowired
    private NotificationService notificationService;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    /**
     * Returns all orders in the system.
     */
    @Transactional
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    /**
     * Returns all orders belonging to a specific customer.
     */
    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    /**
     * Returns all orders for a customer identified by email.
     */
    public List<OrderResponse> getOrdersByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmail(email)
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    /**
     * Finds an order by ID. Throws OrderNotFoundException if not found.
     */
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            throw new OrderNotFoundException(id);
        }
        return order;
    }

    /**
     * Creates a new order with stock validation and deduction.
     * This method is intentionally large, mixing validation, entity creation,
     * stock management, and notification sending in one place.
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customer ID: {}", request.customerId());

        Customer customer = customerRepository.findById(request.customerId()).orElse(null);
        if (customer == null) {
            throw new CustomerNotFoundException(request.customerId());
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setItems(new ArrayList<>());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.items()) {
            Product product = productRepository.findById(itemReq.productId()).orElse(null);
            if (product == null) {
                throw new RuntimeException("Product not found with id: " + itemReq.productId());
            }

            if (product.getStockQty() < itemReq.quantity()) {
                throw new InsufficientStockException(
                        product.getName(), product.getStockQty(), itemReq.quantity());
            }

            product.setStockQty(product.getStockQty() - itemReq.quantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(product.getPrice());
            item.setOrder(order);
            order.getItems().add(item);

            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())));
        }

        order.setTotalAmount(totalAmount);
        order.setStatus(Order.OrderStatus.CONFIRMED);
        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully with ID: {} and total: {}", savedOrder.getId(), totalAmount);

        notificationService.sendOrderStatusNotification(savedOrder, "CONFIRMED");

        return OrderMapper.toResponse(savedOrder);
    }

    /**
     * Updates the status of an existing order and sends a notification.
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);
        notificationService.sendOrderStatusNotification(updated, newStatus.name());
        return OrderMapper.toResponse(updated);
    }

    /**
     * Cancels an order and restores product stock.
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order");
        }

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQty(product.getStockQty() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);
        notificationService.sendOrderStatusNotification(updated, "CANCELLED");
        return OrderMapper.toResponse(updated);
    }

    /**
     * Returns all orders placed today.
     */
    public List<OrderResponse> getOrdersForToday() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return orderRepository.findByCreatedAtBetween(startOfDay, endOfDay)
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }
}
