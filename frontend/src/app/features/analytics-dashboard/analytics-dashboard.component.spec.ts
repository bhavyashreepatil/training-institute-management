import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { AnalyticsService } from '../../core/services/analytics.service';
import { AnalyticsDashboardComponent } from './analytics-dashboard.component';

describe('AnalyticsDashboardComponent', () => {
  let fixture: ComponentFixture<AnalyticsDashboardComponent>;
  let component: AnalyticsDashboardComponent;
  let analyticsServiceSpy: jasmine.SpyObj<AnalyticsService>;

  beforeEach(async () => {
    analyticsServiceSpy = jasmine.createSpyObj<AnalyticsService>('AnalyticsService', [
      'getSummary',
      'getCourseEnrolments',
      'getBatchOccupancy',
      'getMonthlyEnrolments'
    ]);

    analyticsServiceSpy.getSummary.and.returnValue(
      of({
        totalStudents: 10,
        totalCourses: 6,
        totalBatches: 6,
        totalEnrolments: 12
      })
    );
    analyticsServiceSpy.getCourseEnrolments.and.returnValue(
      of([
        { courseId: 1, courseCode: 'CRS-101', courseName: 'Java Full-Stack', enrolmentCount: 4 }
      ])
    );
    analyticsServiceSpy.getBatchOccupancy.and.returnValue(
      of([
        {
          batchId: 1,
          batchCode: 'BCH-01',
          batchName: 'Java Morning',
          maxCapacity: 5,
          occupiedSeats: 4,
          availableSeats: 1,
          overCapacitySeats: 0
        }
      ])
    );
    analyticsServiceSpy.getMonthlyEnrolments.and.returnValue(
      of([{ month: '2026-10', enrolmentCount: 3 }])
    );

    await TestBed.configureTestingModule({
      imports: [AnalyticsDashboardComponent],
      providers: [{ provide: AnalyticsService, useValue: analyticsServiceSpy }]
    }).compileComponents();

    fixture = TestBed.createComponent(AnalyticsDashboardComponent);
    component = fixture.componentInstance;
  });

  it('should render summary cards and compute occupancy totals from API data', () => {
    fixture.detectChanges();

    expect(component.loading).toBeFalse();
    expect(component.summary?.totalStudents).toBe(10);
    expect(component.summary?.totalEnrolments).toBe(12);
    expect(component.selectedOccupancySummary).toEqual({
      occupied: 4,
      available: 1,
      capacity: 5
    });

    const hostText = fixture.nativeElement.textContent as string;
    expect(hostText).toContain('TOTAL STUDENTS');
    expect(hostText).toContain('Student Enrolments by Course');
    expect(hostText).toContain('Batch Occupancy');
    expect(hostText).toContain('Monthly Enrolment Trend');
  });

  it('should display an error message when analytics loading fails', () => {
    analyticsServiceSpy.getSummary.and.returnValue(
      throwError(() => new Error('Unable to reach backend'))
    );

    fixture.detectChanges();

    expect(component.loading).toBeFalse();
    expect(component.errorMessage).toBe('Unable to reach backend');
    expect(fixture.nativeElement.textContent).toContain('Unable to reach backend');
  });
});
