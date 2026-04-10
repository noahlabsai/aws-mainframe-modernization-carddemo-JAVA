package com.cardemo.online;

import com.cardemo.service.ReportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller translating CORPT00C.cbl report generation screen.
 */
@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping(value = "/transactions", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> generateTransactionReport() {
        return ResponseEntity.ok(reportService.generateTransactionReport());
    }
}
