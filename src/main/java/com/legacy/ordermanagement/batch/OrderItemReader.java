package com.legacy.ordermanagement.batch;

import com.legacy.ordermanagement.entity.Order;
import com.legacy.ordermanagement.repository.OrderRepository;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

/**
 * Reader that loads today's orders from the database for the batch job.
 */
@Component
public class OrderItemReader implements ItemReader<Object> {

    private final OrderRepository orderRepository;
    private Iterator<List<Order>> iterator;

    public OrderItemReader(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Object read() {
        if (iterator == null) {
            LocalDateTime startOfDay = LocalDateTime.now()
                    .withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime endOfDay = startOfDay.plusDays(1);
            List<Order> orders = orderRepository.findByCreatedAtBetween(startOfDay, endOfDay);
            iterator = List.of(orders).iterator();
        }
        return iterator.hasNext() ? iterator.next() : null;
    }
}
