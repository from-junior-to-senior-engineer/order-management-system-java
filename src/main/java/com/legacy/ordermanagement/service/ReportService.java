package com.legacy.ordermanagement.service;

import com.legacy.ordermanagement.entity.Order;
import com.legacy.ordermanagement.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for generating daily report summaries.
 */
@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Generates a CSV report of all orders for the given date.
     * Writes the file to /reports directory.
     */
    public String generateDailyReport(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<Order> orders = orderRepository.findByCreatedAtBetween(startOfDay, endOfDay);

        Map<String, Integer> statusCounts = new HashMap<>();
        double totalRevenue = 0.0;

        for (Order order : orders) {
            String status = order.getStatus().name();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
            if (order.getTotalAmount() != null) {
                totalRevenue += order.getTotalAmount().doubleValue();
            }
        }

        Path reportsDir = Paths.get("reports");
        try {
            Files.createDirectories(reportsDir);
        } catch (IOException e) {
            log.error("Failed to create reports directory", e);
            throw new RuntimeException("Failed to create reports directory", e);
        }

        String fileName = "daily_report_" + date + ".csv";
        Path filePath = reportsDir.resolve(fileName);

        StringBuilder csv = new StringBuilder();
        csv.append("date,total_orders,total_revenue\n");
        csv.append(date).append(",").append(orders.size()).append(",").append(String.format("%.2f", totalRevenue)).append("\n\n");
        csv.append("status,count\n");
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            csv.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }

        try {
            Files.writeString(filePath, csv.toString());
            log.info("Daily report written to: {}", filePath.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to write report file: {}", filePath, e);
            throw new RuntimeException("Failed to write report file", e);
        }

        return filePath.toAbsolutePath().toString();
    }
}
