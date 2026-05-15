package com.legacy.ordermanagement.service;

import com.legacy.ordermanagement.entity.Customer;
import com.legacy.ordermanagement.entity.NotificationLog;
import com.legacy.ordermanagement.entity.Order;
import com.legacy.ordermanagement.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for sending and logging notifications.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationLogRepository notificationLogRepository;

    public NotificationService(NotificationLogRepository notificationLogRepository) {
        this.notificationLogRepository = notificationLogRepository;
    }

    /**
     * Sends a status-change notification to the customer and logs it.
     * Simulates sending by writing to logs only.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sendOrderStatusNotification(Order order, String newStatus) {
        Customer customer = order.getCustomer();
        String message = String.format("Dear %s %s, your order #%d status has changed to %s.",
                customer.getFirstName(), customer.getLastName(),
                order.getId(), newStatus);

        log.info("SENDING NOTIFICATION -> To: {} | Subject: Order #{} Status Changed | Body: {}",
                customer.getEmail(), order.getId(), message);

        NotificationLog notificationLog = new NotificationLog();
        notificationLog.setOrder(order);
        notificationLog.setCustomer(customer);
        notificationLog.setNotificationType("ORDER_STATUS_CHANGE");
        notificationLog.setMessage(message);
        notificationLog.setStatus("SENT");

        notificationLogRepository.save(notificationLog);
    }

    /**
     * Returns all notification logs for a given order.
     */
    public List<NotificationLog> getNotificationsForOrder(Long orderId) {
        return notificationLogRepository.findByOrderId(orderId);
    }
}
