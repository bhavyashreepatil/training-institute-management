package com.institute.management.dto.response;

public record BatchOccupancyAnalyticsResponse(
    Long batchId,
    String batchCode,
    String batchName,
    long maxCapacity,
    long occupiedSeats,
    long availableSeats,
    long overCapacitySeats
) {
}
