package com.institute.management.service;

import com.institute.management.dto.response.AnalyticsSummaryResponse;
import com.institute.management.dto.response.BatchOccupancyAnalyticsResponse;
import com.institute.management.dto.response.CourseEnrolmentAnalyticsResponse;
import com.institute.management.dto.response.MonthlyEnrolmentAnalyticsResponse;
import com.institute.management.entity.Batch;
import com.institute.management.enums.BatchStatus;
import com.institute.management.enums.EnrolmentStatus;
import com.institute.management.repository.BatchRepository;
import com.institute.management.repository.CourseRepository;
import com.institute.management.repository.EnrolmentRepository;
import com.institute.management.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final List<BatchStatus> ACTIVE_BATCH_STATUSES = List.of(
        BatchStatus.ONGOING,
        BatchStatus.UPCOMING
    );
    private static final int MAX_RECENT_MONTHS = 12;

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final BatchRepository batchRepository;
    private final EnrolmentRepository enrolmentRepository;

    public AnalyticsSummaryResponse getSummary() {
        return new AnalyticsSummaryResponse(
            studentRepository.count(),
            courseRepository.count(),
            batchRepository.count(),
            enrolmentRepository.count()
        );
    }

    public List<CourseEnrolmentAnalyticsResponse> getCourseEnrolments() {
        return enrolmentRepository.countEnrolmentsGroupedByCourse().stream()
            .map(row -> new CourseEnrolmentAnalyticsResponse(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                ((Number) row[3]).longValue()
            ))
            .toList();
    }

    public List<BatchOccupancyAnalyticsResponse> getBatchOccupancy() {
        List<Batch> activeBatches = batchRepository.findByStatusInWithCourseAndTrainer(ACTIVE_BATCH_STATUSES);
        Map<Long, Long> enrolledCounts = new HashMap<>();
        for (Object[] row : enrolmentRepository.countGroupedByBatchIdAndStatus(EnrolmentStatus.ENROLLED)) {
            enrolledCounts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }

        return activeBatches.stream()
            .map(batch -> {
                long maxCapacity = batch.getMaxCapacity();
                long occupiedSeats = enrolledCounts.getOrDefault(batch.getId(), 0L);
                long availableSeats = Math.max(0L, maxCapacity - occupiedSeats);
                long overCapacitySeats = Math.max(0L, occupiedSeats - maxCapacity);
                return new BatchOccupancyAnalyticsResponse(
                    batch.getId(),
                    batch.getBatchCode(),
                    batch.getBatchName(),
                    maxCapacity,
                    occupiedSeats,
                    availableSeats,
                    overCapacitySeats
                );
            })
            .toList();
    }

    public List<MonthlyEnrolmentAnalyticsResponse> getMonthlyEnrolments() {
        List<MonthlyEnrolmentAnalyticsResponse> allMonths = enrolmentRepository.countEnrolmentsGroupedByMonth().stream()
            .map(row -> {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                long count = ((Number) row[2]).longValue();
                return new MonthlyEnrolmentAnalyticsResponse(
                    String.format("%04d-%02d", year, month),
                    count
                );
            })
            .toList();

        if (allMonths.size() <= MAX_RECENT_MONTHS) {
            return allMonths;
        }
        return allMonths.subList(allMonths.size() - MAX_RECENT_MONTHS, allMonths.size());
    }
}
