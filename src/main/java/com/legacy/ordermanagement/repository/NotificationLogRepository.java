package com.legacy.ordermanagement.repository;

import com.legacy.ordermanagement.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for NotificationLog entities.
 */
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    List<NotificationLog> findByOrderId(Long orderId);

    List<NotificationLog> findByCustomerId(Long customerId);
}
