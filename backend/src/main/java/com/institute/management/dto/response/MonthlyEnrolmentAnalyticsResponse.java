package com.institute.management.dto.response;

public record MonthlyEnrolmentAnalyticsResponse(
    String month,
    long enrolmentCount
) {
}
