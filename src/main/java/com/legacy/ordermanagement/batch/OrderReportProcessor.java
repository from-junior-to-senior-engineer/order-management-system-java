package com.legacy.ordermanagement.batch;

import com.legacy.ordermanagement.entity.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Processor that aggregates orders by status and computes total revenue.
 */
@Component
@SuppressWarnings("unchecked")
public class OrderReportProcessor implements ItemProcessor<Object, Object> {

    private static final Logger log = LoggerFactory.getLogger(OrderReportProcessor.class);

    @Override
    public Object process(Object item) {
        List<Order> orders = (List<Order>) item;
        Map<String, Integer> statusCounts = new HashMap<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalItems = 0;

        for (Order order : orders) {
            String status = order.getStatus().name();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
            totalItems += order.getItems().size();
            if (order.getTotalAmount() != null) {
                totalRevenue = totalRevenue.add(order.getTotalAmount());
            }
        }

        Map<String, Object> report = new HashMap<>();
        report.put("totalOrders", orders.size());
        report.put("totalItems", totalItems);
        report.put("totalRevenue", totalRevenue);
        report.put("statusCounts", statusCounts);

        log.info("Processed {} orders, revenue: {}", orders.size(), totalRevenue);
        return report;
    }
}
