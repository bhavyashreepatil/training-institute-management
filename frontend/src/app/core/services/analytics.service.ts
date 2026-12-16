import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../constants/api.constants';
import {
  AnalyticsSummary,
  BatchOccupancyAnalytics,
  CourseEnrolmentAnalytics,
  MonthlyEnrolmentAnalytics
} from '../models/analytics.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  private readonly http = inject(HttpClient);

  getSummary(): Observable<AnalyticsSummary> {
    return this.http.get<AnalyticsSummary>(API_ENDPOINTS.ANALYTICS_SUMMARY);
  }

  getCourseEnrolments(): Observable<CourseEnrolmentAnalytics[]> {
    return this.http.get<CourseEnrolmentAnalytics[]>(API_ENDPOINTS.ANALYTICS_COURSE_ENROLMENTS);
  }

  getBatchOccupancy(): Observable<BatchOccupancyAnalytics[]> {
    return this.http.get<BatchOccupancyAnalytics[]>(API_ENDPOINTS.ANALYTICS_BATCH_OCCUPANCY);
  }

  getMonthlyEnrolments(): Observable<MonthlyEnrolmentAnalytics[]> {
    return this.http.get<MonthlyEnrolmentAnalytics[]>(API_ENDPOINTS.ANALYTICS_MONTHLY_ENROLMENTS);
  }
}
