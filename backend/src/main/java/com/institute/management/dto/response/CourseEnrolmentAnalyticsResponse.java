package com.institute.management.dto.response;

public record CourseEnrolmentAnalyticsResponse(
    Long courseId,
    String courseCode,
    String courseName,
    long enrolmentCount
) {
}
