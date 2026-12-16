package com.institute.management.dto.response;

public record AnalyticsSummaryResponse(
    long totalStudents,
    long totalCourses,
    long totalBatches,
    long totalEnrolments
) {
}
