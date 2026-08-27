package com.lumiere.api.reports;

import com.lumiere.api.reports.dto.ActivityItemResponse;
import com.lumiere.api.reports.dto.DashboardSummaryResponse;
import com.lumiere.api.reports.dto.NamedSalesStatResponse;
import com.lumiere.api.reports.dto.RevenuePointResponse;
import com.lumiere.api.reports.dto.TopProductStatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard-summary")
    public DashboardSummaryResponse dashboardSummary() {
        return reportService.getDashboardSummary();
    }

    @GetMapping("/revenue-series")
    public List<RevenuePointResponse> revenueSeries(
            @RequestParam String from, @RequestParam String to,
            @RequestParam(defaultValue = "day") String granularity
    ) {
        return reportService.getRevenueSeries(parseStart(from), parseEndExclusive(to), granularity.toLowerCase());
    }

    @GetMapping("/top-products")
    public List<TopProductStatResponse> topProducts(
            @RequestParam String from, @RequestParam String to,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "revenue") String by
    ) {
        return reportService.getTopProducts(parseStart(from), parseEndExclusive(to), limit, by);
    }

    @GetMapping("/sales-by-category")
    public List<NamedSalesStatResponse> salesByCategory(@RequestParam String from, @RequestParam String to) {
        return reportService.getSalesByCategory(parseStart(from), parseEndExclusive(to));
    }

    @GetMapping("/sales-by-brand")
    public List<NamedSalesStatResponse> salesByBrand(@RequestParam String from, @RequestParam String to) {
        return reportService.getSalesByBrand(parseStart(from), parseEndExclusive(to));
    }

    @GetMapping("/sales-by-payment-method")
    public List<NamedSalesStatResponse> salesByPaymentMethod(@RequestParam String from, @RequestParam String to) {
        return reportService.getSalesByPaymentMethod(parseStart(from), parseEndExclusive(to));
    }

    @GetMapping("/recent-activity")
    public List<ActivityItemResponse> recentActivity(@RequestParam(defaultValue = "20") int limit) {
        return reportService.getRecentActivity(limit);
    }

    @GetMapping("/export/orders.csv")
    public ResponseEntity<byte[]> exportOrders(
            @RequestParam(required = false) String from, @RequestParam(required = false) String to
    ) {
        String csv = reportService.exportOrdersCsv(
                from == null ? null : parseStart(from),
                to == null ? null : parseEndExclusive(to)
        );
        return csvResponse(csv, "orders.csv");
    }

    @GetMapping("/export/inventory.csv")
    public ResponseEntity<byte[]> exportInventory() {
        return csvResponse(reportService.exportInventoryCsv(), "inventory.csv");
    }

    private ResponseEntity<byte[]> csvResponse(String csv, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    // Query params arrive as plain "yyyy-MM-dd" dates (from a browser date picker) — treat
    // `from` as that day's start and `to` as the day AFTER (exclusive), in the server's zone.
    private OffsetDateTime parseStart(String date) {
        return LocalDate.parse(date).atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    private OffsetDateTime parseEndExclusive(String date) {
        return LocalDate.parse(date).plusDays(1).atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }
}
