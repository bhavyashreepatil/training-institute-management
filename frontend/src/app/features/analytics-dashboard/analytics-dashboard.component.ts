import { CommonModule } from '@angular/common';
import {
  ChangeDetectorRef,
  Component,
  DestroyRef,
  ElementRef,
  OnDestroy,
  OnInit,
  ViewChild,
  inject
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Chart, ChartConfiguration } from 'chart.js/auto';
import { forkJoin } from 'rxjs';
import {
  AnalyticsSummary,
  BatchOccupancyAnalytics,
  CourseEnrolmentAnalytics,
  MonthlyEnrolmentAnalytics
} from '../../core/models/analytics.model';
import { AnalyticsService } from '../../core/services/analytics.service';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { LoadingIndicatorComponent } from '../../shared/components/loading-indicator/loading-indicator.component';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';

@Component({
  selector: 'app-analytics-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    PageHeaderComponent,
    LoadingIndicatorComponent,
    EmptyStateComponent
  ],
  templateUrl: './analytics-dashboard.component.html',
  styleUrl: './analytics-dashboard.component.scss'
})
export class AnalyticsDashboardComponent implements OnInit, OnDestroy {
  private readonly analyticsService = inject(AnalyticsService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);

  @ViewChild('courseBarCanvas') courseBarCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('batchDoughnutCanvas') batchDoughnutCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('monthlyLineCanvas') monthlyLineCanvas?: ElementRef<HTMLCanvasElement>;

  summary: AnalyticsSummary | null = null;
  courseEnrolments: CourseEnrolmentAnalytics[] = [];
  batchOccupancy: BatchOccupancyAnalytics[] = [];
  monthlyEnrolments: MonthlyEnrolmentAnalytics[] = [];

  selectedBatchId: number | 'ALL' = 'ALL';
  loading = true;
  errorMessage = '';

  private courseChart?: Chart;
  private batchChart?: Chart;
  private monthlyChart?: Chart;

  ngOnInit(): void {
    this.loadAnalytics();
  }

  ngOnDestroy(): void {
    this.destroyCharts();
  }

  loadAnalytics(): void {
    this.loading = true;
    this.errorMessage = '';
    this.destroyCharts();

    forkJoin({
      summary: this.analyticsService.getSummary(),
      courseEnrolments: this.analyticsService.getCourseEnrolments(),
      batchOccupancy: this.analyticsService.getBatchOccupancy(),
      monthlyEnrolments: this.analyticsService.getMonthlyEnrolments()
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (data) => {
          this.summary = data.summary;
          this.courseEnrolments = data.courseEnrolments;
          this.batchOccupancy = data.batchOccupancy;
          this.monthlyEnrolments = data.monthlyEnrolments;
          this.selectedBatchId = 'ALL';
          this.loading = false;
          this.cdr.detectChanges();
          this.renderCharts();
        },
        error: (err: Error) => {
          this.errorMessage = err.message;
          this.loading = false;
        }
      });
  }

  get hasSummaryData(): boolean {
    if (!this.summary) {
      return false;
    }
    return (
      this.summary.totalStudents > 0 ||
      this.summary.totalCourses > 0 ||
      this.summary.totalBatches > 0 ||
      this.summary.totalEnrolments > 0
    );
  }

  get overCapacityBatches(): BatchOccupancyAnalytics[] {
    return this.batchOccupancy.filter((batch) => batch.overCapacitySeats > 0);
  }

  get selectedOccupancySummary(): { occupied: number; available: number; capacity: number } {
    if (this.selectedBatchId === 'ALL') {
      return this.batchOccupancy.reduce(
        (acc, item) => ({
          occupied: acc.occupied + item.occupiedSeats,
          available: acc.available + item.availableSeats,
          capacity: acc.capacity + item.maxCapacity
        }),
        { occupied: 0, available: 0, capacity: 0 }
      );
    }

    const match = this.batchOccupancy.find((item) => item.batchId === Number(this.selectedBatchId));
    if (!match) {
      return { occupied: 0, available: 0, capacity: 0 };
    }
    return {
      occupied: match.occupiedSeats,
      available: match.availableSeats,
      capacity: match.maxCapacity
    };
  }

  onBatchSelectionChange(): void {
    this.renderBatchOccupancyChart();
  }

  private renderCharts(): void {
    this.renderCourseEnrolmentsChart();
    this.renderBatchOccupancyChart();
    this.renderMonthlyEnrolmentsChart();
  }

  private renderCourseEnrolmentsChart(): void {
    this.courseChart?.destroy();
    const canvas = this.courseBarCanvas?.nativeElement;
    if (!canvas || this.courseEnrolments.length === 0) {
      return;
    }

    const config: ChartConfiguration<'bar'> = {
      type: 'bar',
      data: {
        labels: this.courseEnrolments.map((item) => item.courseName),
        datasets: [
          {
            label: 'Enrolments',
            data: this.courseEnrolments.map((item) => item.enrolmentCount),
            backgroundColor: '#1d4ed8',
            borderRadius: 6,
            maxBarThickness: 44
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              title: (items) => {
                const index = items[0]?.dataIndex ?? 0;
                const item = this.courseEnrolments[index];
                return item ? `${item.courseName} (${item.courseCode})` : '';
              }
            }
          }
        },
        scales: {
          x: {
            grid: { display: false },
            ticks: {
              color: '#334155',
              maxRotation: 30,
              minRotation: 0
            }
          },
          y: {
            beginAtZero: true,
            ticks: {
              precision: 0,
              color: '#475569'
            },
            title: {
              display: true,
              text: 'Enrolments',
              color: '#334155'
            }
          }
        }
      }
    };

    this.courseChart = new Chart(canvas, config);
  }

  private renderBatchOccupancyChart(): void {
    this.batchChart?.destroy();
    const canvas = this.batchDoughnutCanvas?.nativeElement;
    if (!canvas || this.batchOccupancy.length === 0) {
      return;
    }

    const totals = this.selectedOccupancySummary;
    const config: ChartConfiguration<'doughnut'> = {
      type: 'doughnut',
      data: {
        labels: ['Occupied Seats', 'Available Seats'],
        datasets: [
          {
            data: [totals.occupied, totals.available],
            backgroundColor: ['#0f766e', '#cbd5e1'],
            borderColor: '#ffffff',
            borderWidth: 2
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '64%',
        plugins: {
          legend: {
            position: 'bottom',
            labels: {
              color: '#1e293b',
              padding: 16
            }
          }
        }
      }
    };

    this.batchChart = new Chart(canvas, config);
  }

  private renderMonthlyEnrolmentsChart(): void {
    this.monthlyChart?.destroy();
    const canvas = this.monthlyLineCanvas?.nativeElement;
    if (!canvas || this.monthlyEnrolments.length === 0) {
      return;
    }

    const config: ChartConfiguration<'line'> = {
      type: 'line',
      data: {
        labels: this.monthlyEnrolments.map((item) => this.formatMonthLabel(item.month)),
        datasets: [
          {
            label: 'Enrolments',
            data: this.monthlyEnrolments.map((item) => item.enrolmentCount),
            borderColor: '#1d4ed8',
            backgroundColor: 'rgba(29, 78, 216, 0.12)',
            fill: true,
            tension: 0.25,
            pointRadius: 4,
            pointBackgroundColor: '#1e40af'
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false }
        },
        scales: {
          x: {
            grid: { display: false },
            ticks: { color: '#334155' }
          },
          y: {
            beginAtZero: true,
            ticks: {
              precision: 0,
              color: '#475569'
            },
            title: {
              display: true,
              text: 'Enrolments',
              color: '#334155'
            }
          }
        }
      }
    };

    this.monthlyChart = new Chart(canvas, config);
  }

  private formatMonthLabel(yearMonth: string): string {
    const [yearText, monthText] = yearMonth.split('-');
    const year = Number(yearText);
    const month = Number(monthText);
    if (!year || !month) {
      return yearMonth;
    }
    const date = new Date(Date.UTC(year, month - 1, 1));
    return date.toLocaleDateString('en-US', { month: 'short', year: 'numeric', timeZone: 'UTC' });
  }

  private destroyCharts(): void {
    this.courseChart?.destroy();
    this.batchChart?.destroy();
    this.monthlyChart?.destroy();
    this.courseChart = undefined;
    this.batchChart = undefined;
    this.monthlyChart = undefined;
  }
}
