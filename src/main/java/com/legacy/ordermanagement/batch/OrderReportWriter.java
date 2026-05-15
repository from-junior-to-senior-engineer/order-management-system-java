package com.legacy.ordermanagement.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;

/**
 * Writer that outputs the aggregated report as a CSV file.
 */
@Component
@SuppressWarnings("unchecked")
public class OrderReportWriter implements ItemWriter<Object> {

    private static final Logger log = LoggerFactory.getLogger(OrderReportWriter.class);

    @Override
    public void write(Chunk<? extends Object> chunk) throws IOException {
        Path reportsDir = Paths.get("reports");
        Files.createDirectories(reportsDir);

        String fileName = "daily_report_" + LocalDate.now() + ".csv";
        Path filePath = reportsDir.resolve(fileName);

        Map<String, Object> report = (Map<String, Object>) chunk.getItems().get(0);
        Map<String, Integer> statusCounts = (Map<String, Integer>) report.get("statusCounts");

        StringBuilder csv = new StringBuilder();
        csv.append("date,metric,value\n");
        csv.append(LocalDate.now()).append(",total_orders,").append(report.get("totalOrders")).append("\n");
        csv.append(LocalDate.now()).append(",total_items,").append(report.get("totalItems")).append("\n");
        csv.append(LocalDate.now()).append(",total_revenue,").append(report.get("totalRevenue")).append("\n\n");

        csv.append("date,status,count\n");
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            csv.append(LocalDate.now()).append(",").append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }

        Files.writeString(filePath, csv.toString());
        log.info("Batch report written to: {}", filePath.toAbsolutePath());
    }
}
