package com.lezki.activity_tracker.controller;

import com.lezki.activity_tracker.dto.response.DailySummaryResponse;
import com.lezki.activity_tracker.dto.response.WeeklyReportResponse;
import com.lezki.activity_tracker.service.DailySummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
@Tag(name = "Analytics & Reports", description = "Daily goal summary and 7-day progress analytics")
public class AnalyticsController {

    private final DailySummaryService dailySummaryService;

    @GetMapping("/daily-summary")
    @Operation(summary = "Get daily calorie & step summary for a user (defaults to today)")
    public ResponseEntity<DailySummaryResponse> getDailySummary(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return ResponseEntity.ok(dailySummaryService.getDailySummary(userId, targetDate));
    }

    @GetMapping("/weekly-report")
    @Operation(summary = "Get 7-day progress report starting from startDate (defaults to 6 days ago)")
    public ResponseEntity<WeeklyReportResponse> getWeeklyReport(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate
    ) {
        LocalDate targetStartDate = (startDate != null) ? startDate : LocalDate.now().minusDays(6);
        return ResponseEntity.ok(dailySummaryService.getWeeklyReport(userId, targetStartDate));
    }
}
