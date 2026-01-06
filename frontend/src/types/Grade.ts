// Types for Grade entity
export interface Grade {
  id?: string;
  studentId: string;
  studentName: string;
  subject: string;
  score: number;
  weight?: number;
  category?: string;
  latitude?: number;
  longitude?: number;
  createdAt?: string;
  updatedAt?: string;
  isPassing?: boolean;
  weightedScore?: number;
  letterGrade?: string;
}

export interface GradeRequest {
  studentId: string;
  studentName: string;
  subject: string;
  score: number;
  weight?: number;
  category?: string;
  latitude?: number;
  longitude?: number;
}

export interface GradeFilterRequest {
  studentId?: string;
  category?: string;
  minScore?: number;
  maxScore?: number;
  minWeight?: number;
  maxWeight?: number;
  startDate?: string;
  endDate?: string;
  latitude?: number;
  longitude?: number;
  radiusKm?: number;
}

export interface AverageResponse {
  studentId: string;
  simpleAverage: number;
  weightedAverage: number;
  totalGrades: number;
  letterGrade: string;
  isPassing: boolean;
}

export interface SystemInfo {
  applicationName: string;
  version: string;
  javaVersion: string;
  javaVendor: string;
  kotlinVersion: string;
  springBootVersion: string;
  environment: string;
  uptime: number;
  timestamp: string;
}

export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  validationErrors?: Record<string, string>;
}

export interface Location {
  latitude: number;
  longitude: number;
}

export interface NearbySearchParams {
  latitude: number;
  longitude: number;
  radiusKm: number;
}

export const CATEGORIES = [
  'Exam',
  'Quiz',
  'Homework',
  'Project',
  'Participation',
  'Other'
] as const;

export type Category = typeof CATEGORIES[number];
