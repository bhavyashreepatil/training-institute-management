export interface AnalyticsSummary {
  totalStudents: number;
  totalCourses: number;
  totalBatches: number;
  totalEnrolments: number;
}

export interface CourseEnrolmentAnalytics {
  courseId: number;
  courseCode: string;
  courseName: string;
  enrolmentCount: number;
}

export interface BatchOccupancyAnalytics {
  batchId: number;
  batchCode: string;
  batchName: string;
  maxCapacity: number;
  occupiedSeats: number;
  availableSeats: number;
  overCapacitySeats: number;
}

export interface MonthlyEnrolmentAnalytics {
  month: string;
  enrolmentCount: number;
}
