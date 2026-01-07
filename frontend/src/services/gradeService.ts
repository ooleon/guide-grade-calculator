import axios, { AxiosInstance, AxiosError } from 'axios';
import { 
  Grade, 
  GradeRequest, 
  GradeFilterRequest,
  AverageResponse, 
  SystemInfo,
  NearbySearchParams 
} from '../types/Grade';

// API Configuration
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

// Axios instance with default configuration
const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
});

// Request interceptor for logging
apiClient.interceptors.request.use(
  (config) => {
    console.log(`API Request: ${config.method?.toUpperCase()} ${config.url}`);
    return config;
  },
  (error) => {
    console.error('API Request Error:', error);
    return Promise.reject(error);
  }
);

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => {
    console.log(`API Response: ${response.status} ${response.config.url}`);
    return response;
  },
  (error: AxiosError) => {
    console.error('API Response Error:', error);
    if (error.response) {
      console.error('Error data:', error.response.data);
      console.error('Error status:', error.response.status);
    } else if (error.request) {
      console.error('No response received:', error.request);
    }
    return Promise.reject(error);
  }
);

// Grade API Service
export const gradeService = {
  // Create a new grade
  createGrade: async (grade: GradeRequest): Promise<Grade> => {
    const response = await apiClient.post<Grade>('/grades', grade);
    return response.data;
  },

  // Get all grades
  getAllGrades: async (): Promise<Grade[]> => {
    const response = await apiClient.get<Grade[]>('/grades');
    return response.data;
  },

  // Get grade by ID
  getGradeById: async (id: string): Promise<Grade> => {
    const response = await apiClient.get<Grade>(`/grades/${id}`);
    return response.data;
  },

  // Update grade
  updateGrade: async (id: string, grade: GradeRequest): Promise<Grade> => {
    const response = await apiClient.put<Grade>(`/grades/${id}`, grade);
    return response.data;
  },

  // Delete grade
  deleteGrade: async (id: string): Promise<void> => {
    await apiClient.delete(`/grades/${id}`);
  },

  // Get grades by student ID
  getGradesByStudent: async (studentId: string): Promise<Grade[]> => {
    const response = await apiClient.get<Grade[]>(`/grades/student/${studentId}`);
    return response.data;
  },

  // Get grades by category
  getGradesByCategory: async (category: string): Promise<Grade[]> => {
    const response = await apiClient.get<Grade[]>(`/grades/category/${category}`);
    return response.data;
  },

  // Filter grades with advanced criteria
  filterGrades: async (filter: GradeFilterRequest): Promise<Grade[]> => {
    const response = await apiClient.post<Grade[]>('/grades/filter', filter);
    return response.data;
  },

  // Find grades nearby a location
  findNearby: async (params: NearbySearchParams): Promise<Grade[]> => {
    const response = await apiClient.get<Grade[]>('/grades/nearby', {
      params: {
        lat: params.latitude,
        lon: params.longitude,
        radiusKm: params.radiusKm
      }
    });
    return response.data;
  },

  // Calculate student average
  calculateAverage: async (studentId: string): Promise<AverageResponse> => {
    const response = await apiClient.get<AverageResponse>(`/grades/calculate/${studentId}`);
    return response.data;
  },
};

// System API Service
export const systemService = {
  // Get system information (Java version, etc.)
  getSystemInfo: async (): Promise<SystemInfo> => {
    const response = await apiClient.get<SystemInfo>('/system/info');
    return response.data;
  },

  // Health check
  healthCheck: async (): Promise<{ status: string; timestamp: string }> => {
    const response = await apiClient.get<{ status: string; timestamp: string }>('/system/health');
    return response.data;
  },
};

// Helper function to check if backend is available
export const isBackendAvailable = async (): Promise<boolean> => {
  try {
    await systemService.healthCheck();
    return true;
  } catch (error) {
    return false;
  }
};

export default apiClient;
