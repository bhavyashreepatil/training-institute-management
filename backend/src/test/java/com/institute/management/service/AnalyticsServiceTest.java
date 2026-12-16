package com.institute.management.service;

import com.institute.management.dto.response.AnalyticsSummaryResponse;
import com.institute.management.dto.response.BatchOccupancyAnalyticsResponse;
import com.institute.management.dto.response.CourseEnrolmentAnalyticsResponse;
import com.institute.management.dto.response.MonthlyEnrolmentAnalyticsResponse;
import com.institute.management.entity.Batch;
import com.institute.management.entity.Course;
import com.institute.management.entity.Trainer;
import com.institute.management.enums.BatchMode;
import com.institute.management.enums.BatchStatus;
import com.institute.management.enums.EnrolmentStatus;
import com.institute.management.repository.BatchRepository;
import com.institute.management.repository.CourseRepository;
import com.institute.management.repository.EnrolmentRepository;
import com.institute.management.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private BatchRepository batchRepository;

    @Mock
    private EnrolmentRepository enrolmentRepository;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService(
            studentRepository,
            courseRepository,
            batchRepository,
            enrolmentRepository
        );
    }

    @Test
    void getSummaryShouldReturnAggregateCounts() {
        when(studentRepository.count()).thenReturn(10L);
        when(courseRepository.count()).thenReturn(6L);
        when(batchRepository.count()).thenReturn(6L);
        when(enrolmentRepository.count()).thenReturn(12L);

        AnalyticsSummaryResponse summary = analyticsService.getSummary();

        assertThat(summary.totalStudents()).isEqualTo(10L);
        assertThat(summary.totalCourses()).isEqualTo(6L);
        assertThat(summary.totalBatches()).isEqualTo(6L);
        assertThat(summary.totalEnrolments()).isEqualTo(12L);
    }

    @Test
    void getCourseEnrolmentsShouldMapRows() {
        when(enrolmentRepository.countEnrolmentsGroupedByCourse()).thenReturn(List.of(
            new Object[]{1L, "CRS-101", "Java Full-Stack", 4L},
            new Object[]{2L, "CRS-102", "Angular 20", 0L}
        ));

        List<CourseEnrolmentAnalyticsResponse> result = analyticsService.getCourseEnrolments();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).courseName()).isEqualTo("Java Full-Stack");
        assertThat(result.get(0).enrolmentCount()).isEqualTo(4L);
        assertThat(result.get(1).enrolmentCount()).isZero();
    }

    @Test
    void getBatchOccupancyShouldClampAvailableSeatsAndSurfaceOverCapacity() {
        Course course = Course.builder().id(1L).courseCode("CRS-1").title("Java").active(true).build();
        Trainer trainer = Trainer.builder().id(1L).employeeCode("TRN-1").fullName("Aarav").active(true).build();

        Batch normalBatch = Batch.builder()
            .id(1L).batchCode("BCH-1").batchName("Java Morning").course(course).trainer(trainer)
            .startDate(LocalDate.of(2026, 10, 1)).endDate(LocalDate.of(2027, 1, 20))
            .scheduleTimings("09:00 - 12:00").mode(BatchMode.HYBRID).maxCapacity(10).status(BatchStatus.ONGOING)
            .build();
        Batch overCapacityBatch = Batch.builder()
            .id(2L).batchCode("BCH-2").batchName("Angular Evening").course(course).trainer(trainer)
            .startDate(LocalDate.of(2026, 10, 15)).endDate(LocalDate.of(2027, 1, 10))
            .scheduleTimings("18:30 - 20:30").mode(BatchMode.ONLINE).maxCapacity(5).status(BatchStatus.UPCOMING)
            .build();

        when(batchRepository.findByStatusInWithCourseAndTrainer(anyList()))
            .thenReturn(List.of(normalBatch, overCapacityBatch));
        when(enrolmentRepository.countGroupedByBatchIdAndStatus(EnrolmentStatus.ENROLLED))
            .thenReturn(List.of(
                new Object[]{1L, 4L},
                new Object[]{2L, 7L}
            ));

        List<BatchOccupancyAnalyticsResponse> result = analyticsService.getBatchOccupancy();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).occupiedSeats()).isEqualTo(4L);
        assertThat(result.get(0).availableSeats()).isEqualTo(6L);
        assertThat(result.get(0).overCapacitySeats()).isZero();

        assertThat(result.get(1).occupiedSeats()).isEqualTo(7L);
        assertThat(result.get(1).availableSeats()).isZero();
        assertThat(result.get(1).overCapacitySeats()).isEqualTo(2L);
    }

    @Test
    void getMonthlyEnrolmentsShouldFormatAndLimitToRecentTwelveMonths() {
        List<Object[]> fourteenMonths = List.of(
            new Object[]{2025, 11, 1L},
            new Object[]{2025, 12, 2L},
            new Object[]{2026, 1, 3L},
            new Object[]{2026, 2, 4L},
            new Object[]{2026, 3, 5L},
            new Object[]{2026, 4, 6L},
            new Object[]{2026, 5, 7L},
            new Object[]{2026, 6, 8L},
            new Object[]{2026, 7, 9L},
            new Object[]{2026, 8, 10L},
            new Object[]{2026, 9, 11L},
            new Object[]{2026, 10, 12L},
            new Object[]{2026, 11, 13L},
            new Object[]{2026, 12, 14L}
        );
        when(enrolmentRepository.countEnrolmentsGroupedByMonth()).thenReturn(fourteenMonths);

        List<MonthlyEnrolmentAnalyticsResponse> result = analyticsService.getMonthlyEnrolments();

        assertThat(result).hasSize(12);
        assertThat(result.get(0).month()).isEqualTo("2026-01");
        assertThat(result.get(11).month()).isEqualTo("2026-12");
        assertThat(result.get(11).enrolmentCount()).isEqualTo(14L);
    }
}
