package com.institute.management.controller;

import com.institute.management.dto.response.AnalyticsSummaryResponse;
import com.institute.management.dto.response.BatchOccupancyAnalyticsResponse;
import com.institute.management.dto.response.CourseEnrolmentAnalyticsResponse;
import com.institute.management.dto.response.MonthlyEnrolmentAnalyticsResponse;
import com.institute.management.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryResponse> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/course-enrolments")
    public ResponseEntity<List<CourseEnrolmentAnalyticsResponse>> getCourseEnrolments() {
        return ResponseEntity.ok(analyticsService.getCourseEnrolments());
    }

    @GetMapping("/batch-occupancy")
    public ResponseEntity<List<BatchOccupancyAnalyticsResponse>> getBatchOccupancy() {
        return ResponseEntity.ok(analyticsService.getBatchOccupancy());
    }

    @GetMapping("/monthly-enrolments")
    public ResponseEntity<List<MonthlyEnrolmentAnalyticsResponse>> getMonthlyEnrolments() {
        return ResponseEntity.ok(analyticsService.getMonthlyEnrolments());
    }
}
