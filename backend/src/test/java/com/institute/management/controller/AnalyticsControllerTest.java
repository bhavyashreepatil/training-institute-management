package com.institute.management.controller;

import com.institute.management.dto.response.AnalyticsSummaryResponse;
import com.institute.management.dto.response.BatchOccupancyAnalyticsResponse;
import com.institute.management.dto.response.CourseEnrolmentAnalyticsResponse;
import com.institute.management.dto.response.MonthlyEnrolmentAnalyticsResponse;
import com.institute.management.exception.GlobalExceptionHandler;
import com.institute.management.service.AnalyticsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalyticsController.class)
@Import(GlobalExceptionHandler.class)
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyticsService analyticsService;

    @Test
    void getSummaryShouldReturn200WithCounts() throws Exception {
        when(analyticsService.getSummary()).thenReturn(new AnalyticsSummaryResponse(10L, 6L, 6L, 12L));

        mockMvc.perform(get("/api/v1/analytics/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalStudents").value(10))
            .andExpect(jsonPath("$.totalCourses").value(6))
            .andExpect(jsonPath("$.totalBatches").value(6))
            .andExpect(jsonPath("$.totalEnrolments").value(12));
    }

    @Test
    void getCourseEnrolmentsShouldReturn200WithList() throws Exception {
        when(analyticsService.getCourseEnrolments()).thenReturn(List.of(
            new CourseEnrolmentAnalyticsResponse(1L, "CRS-101", "Java Full-Stack", 4L)
        ));

        mockMvc.perform(get("/api/v1/analytics/course-enrolments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].courseName").value("Java Full-Stack"))
            .andExpect(jsonPath("$[0].enrolmentCount").value(4));
    }

    @Test
    void getBatchOccupancyShouldReturn200WithList() throws Exception {
        when(analyticsService.getBatchOccupancy()).thenReturn(List.of(
            new BatchOccupancyAnalyticsResponse(1L, "BCH-1", "Java Morning", 5L, 4L, 1L, 0L)
        ));

        mockMvc.perform(get("/api/v1/analytics/batch-occupancy"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].batchName").value("Java Morning"))
            .andExpect(jsonPath("$[0].occupiedSeats").value(4))
            .andExpect(jsonPath("$[0].availableSeats").value(1));
    }

    @Test
    void getMonthlyEnrolmentsShouldReturn200WithList() throws Exception {
        when(analyticsService.getMonthlyEnrolments()).thenReturn(List.of(
            new MonthlyEnrolmentAnalyticsResponse("2026-10", 3L)
        ));

        mockMvc.perform(get("/api/v1/analytics/monthly-enrolments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].month").value("2026-10"))
            .andExpect(jsonPath("$[0].enrolmentCount").value(3));
    }
}
