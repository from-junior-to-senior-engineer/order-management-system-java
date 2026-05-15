package com.legacy.ordermanagement.controller;

import com.legacy.ordermanagement.dto.request.OrderRequest;
import com.legacy.ordermanagement.dto.response.OrderResponse;
import com.legacy.ordermanagement.entity.Order;
import com.legacy.ordermanagement.service.OrderService;
import com.legacy.ordermanagement.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST controller for order management.
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order management endpoints")
public class OrderController {

    private final OrderService orderService;
    private final ReportService reportService;
    private final JobLauncher jobLauncher;
    private final Job dailyReportJob;

    public OrderController(OrderService orderService,
                           ReportService reportService,
                           JobLauncher jobLauncher,
                           Job dailyReportJob) {
        this.orderService = orderService;
        this.reportService = reportService;
        this.jobLauncher = jobLauncher;
        this.dailyReportJob = dailyReportJob;
    }

    @GetMapping
    @Operation(summary = "List all orders (admin only)")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's orders")
    public ResponseEntity<List<OrderResponse>> getMyOrders() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        // Note: this assumes customer email matches the auth principal
        return ResponseEntity.ok(orderService.getOrdersByCustomerEmail(email));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID", description = "Returns the raw Order entity directly (no DTO)")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        // Legacy: exposing entity directly instead of using DTO
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new order")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @RequestParam Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    @PostMapping("/reports/daily")
    @Operation(summary = "Trigger the daily report batch job")
    public ResponseEntity<Map<String, String>> runDailyReport() throws Exception {
        String filePath = reportService.generateDailyReport(LocalDate.now());

        JobExecution execution = jobLauncher.run(dailyReportJob,
                new JobParametersBuilder()
                        .addString("date", LocalDate.now().toString())
                        .addLong("timestamp", System.currentTimeMillis())
                        .toJobParameters());

        return ResponseEntity.ok(Map.of(
                "status", "COMPLETED",
                "jobExecutionId", execution.getId().toString(),
                "reportPath", filePath
        ));
    }
}
