# ARCHIVOS FRONTEND Y TESTS COMPLETOS

## App.tsx (Main Component)
**Path**: `frontend/src/App.tsx`

```typescript
import React, { useState, useEffect } from 'react';
import GradeForm from './components/GradeForm';
import GradeList from './components/GradeList';
import FilterPanel from './components/FilterPanel';
import AverageCalculator from './components/AverageCalculator';
import Footer from './components/Footer';
import { gradeService } from './services/gradeService';
import { Grade, GradeRequest, GradeFilterRequest } from './types/Grade';
import './App.css';

function App() {
  const [grades, setGrades] = useState<Grade[]>([]);
  const [filteredGrades, setFilteredGrades] = useState<Grade[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [editingGrade, setEditingGrade] = useState<Grade | null>(null);
  const [isFiltering, setIsFiltering] = useState(false);

  useEffect(() => {
    loadGrades();
  }, []);

  const loadGrades = async () => {
    try {
      setLoading(true);
      const data = await gradeService.getAllGrades();
      setGrades(data);
      setFilteredGrades(data);
      setError(null);
    } catch (err: any) {
      setError('Failed to load grades: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const handleCreateGrade = async (gradeRequest: GradeRequest) => {
    try {
      if (editingGrade) {
        const updated = await gradeService.updateGrade(editingGrade.id!, gradeRequest);
        setGrades(grades.map(g => g.id === updated.id ? updated : g));
        setFilteredGrades(filteredGrades.map(g => g.id === updated.id ? updated : g));
        setSuccessMessage('Grade updated successfully!');
        setEditingGrade(null);
      } else {
        const created = await gradeService.createGrade(gradeRequest);
        setGrades([...grades, created]);
        setFilteredGrades([...filteredGrades, created]);
        setSuccessMessage('Grade added successfully!');
      }
      setError(null);
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err: any) {
      setError('Failed to save grade: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleDeleteGrade = async (id: string) => {
    if (!window.confirm('Are you sure you want to delete this grade?')) {
      return;
    }

    try {
      await gradeService.deleteGrade(id);
      setGrades(grades.filter(g => g.id !== id));
      setFilteredGrades(filteredGrades.filter(g => g.id !== id));
      setSuccessMessage('Grade deleted successfully!');
      setError(null);
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err: any) {
      setError('Failed to delete grade: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleEditGrade = (grade: Grade) => {
    setEditingGrade(grade);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelEdit = () => {
    setEditingGrade(null);
  };

  const handleFilter = async (filter: GradeFilterRequest) => {
    try {
      setLoading(true);
      const filtered = await gradeService.filterGrades(filter);
      setFilteredGrades(filtered);
      setIsFiltering(true);
      setError(null);
    } catch (err: any) {
      setError('Failed to filter grades: ' + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const handleClearFilter = () => {
    setFilteredGrades(grades);
    setIsFiltering(false);
  };

  return (
    <div className="App">
      <header className="app-header">
        <h1>📊 Grade Calculator</h1>
        <p>Manage and calculate student grades with geolocation</p>
      </header>

      <main className="app-main">
        {error && (
          <div className="alert alert-error">
            <span>❌</span> {error}
          </div>
        )}
        {successMessage && (
          <div className="alert alert-success">
            <span>✓</span> {successMessage}
          </div>
        )}

        <section className="section">
          <div className="section-header">
            <h2>{editingGrade ? 'Edit Grade' : 'Add New Grade'}</h2>
            {editingGrade && (
              <button onClick={handleCancelEdit} className="btn btn-secondary">
                Cancel Edit
              </button>
            )}
          </div>
          <GradeForm
            onSubmit={handleCreateGrade}
            initialData={editingGrade ? {
              studentId: editingGrade.studentId,
              studentName: editingGrade.studentName,
              subject: editingGrade.subject,
              score: editingGrade.score,
              weight: editingGrade.weight,
              category: editingGrade.category,
              latitude: editingGrade.latitude,
              longitude: editingGrade.longitude,
            } : undefined}
            isEditing={!!editingGrade}
          />
        </section>

        <section className="section">
          <AverageCalculator />
        </section>

        <section className="section">
          <FilterPanel onFilter={handleFilter} onClear={handleClearFilter} />
        </section>

        <section className="section">
          <div className="section-header">
            <h2>
              {isFiltering ? 'Filtered' : 'All'} Grades ({filteredGrades.length})
            </h2>
            {isFiltering && (
              <button onClick={handleClearFilter} className="btn btn-sm btn-secondary">
                Show All
              </button>
            )}
          </div>

          {loading ? (
            <div className="loading">Loading grades...</div>
          ) : (
            <GradeList
              grades={filteredGrades}
              onDelete={handleDeleteGrade}
              onEdit={handleEditGrade}
            />
          )}
        </section>
      </main>

      <Footer />
    </div>
  );
}

export default App;
```

## AverageCalculator.tsx
**Path**: `frontend/src/components/AverageCalculator.tsx`

```typescript
import React, { useState } from 'react';
import { AverageResponse } from '../types/Grade';
import { gradeService } from '../services/gradeService';

const AverageCalculator: React.FC = () => {
  const [studentId, setStudentId] = useState('');
  const [average, setAverage] = useState<AverageResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleCalculate = async () => {
    if (!studentId.trim()) {
      setError('Please enter a Student ID');
      return;
    }

    setLoading(true);
    setError('');
    
    try {
      const result = await gradeService.calculateAverage(studentId);
      setAverage(result);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to calculate average');
      setAverage(null);
    } finally {
      setLoading(false);
    }
  };

  const getLetterGradeClass = (grade: string): string => {
    switch (grade) {
      case 'A': return 'grade-a';
      case 'B': return 'grade-b';
      case 'C': return 'grade-c';
      case 'D': return 'grade-d';
      default: return 'grade-f';
    }
  };

  return (
    <div className="average-calculator">
      <h3>Calculate Student Average</h3>
      
      <div className="calculator-input">
        <input
          type="text"
          placeholder="Enter Student ID"
          value={studentId}
          onChange={(e) => {
            setStudentId(e.target.value);
            setError('');
          }}
          onKeyPress={(e) => e.key === 'Enter' && handleCalculate()}
        />
        <button 
          onClick={handleCalculate} 
          disabled={loading}
          className="btn btn-primary"
        >
          {loading ? 'Calculating...' : 'Calculate'}
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      {average && (
        <div className="average-result">
          <div className="result-header">
            <h4>Results for Student: {average.studentId}</h4>
            <span className={`status-badge ${average.isPassing ? 'passing' : 'failing'}`}>
              {average.isPassing ? '✓ PASSING' : '✗ FAILING'}
            </span>
          </div>

          <div className="metrics-grid">
            <div className="metric-card">
              <div className="metric-label">Simple Average</div>
              <div className="metric-value">
                {average.simpleAverage.toFixed(2)}%
              </div>
            </div>

            <div className="metric-card">
              <div className="metric-label">Weighted Average</div>
              <div className="metric-value">
                {average.weightedAverage.toFixed(2)}%
              </div>
            </div>

            <div className="metric-card">
              <div className="metric-label">Letter Grade</div>
              <div className={`metric-value letter ${getLetterGradeClass(average.letterGrade)}`}>
                {average.letterGrade}
              </div>
            </div>

            <div className="metric-card">
              <div className="metric-label">Total Grades</div>
              <div className="metric-value">
                {average.totalGrades}
              </div>
            </div>
          </div>

          <div className="grade-info">
            <p>
              {average.isPassing 
                ? '🎉 Great job! This student is meeting the passing criteria.'
                : '⚠️ This student needs improvement to reach the passing threshold (60%).'}
            </p>
          </div>
        </div>
      )}
    </div>
  );
};

export default AverageCalculator;
```

## App.css (Estilos completos)
**Path**: `frontend/src/App.css`

Ver archivo App.css en el próximo documento por límite de espacio.

## TESTS

### gradeService.test.ts
**Path**: `frontend/src/services/__tests__/gradeService.test.ts`

```typescript
import axios from 'axios';
import MockAdapter from 'axios-mock-adapter';
import { gradeService, systemService, isBackendAvailable } from '../gradeService';
import { Grade, GradeRequest } from '../../types/Grade';

describe('gradeService', () => {
  let mock: MockAdapter;

  beforeEach(() => {
    mock = new MockAdapter(axios);
  });

  afterEach(() => {
    mock.restore();
  });

  describe('createGrade', () => {
    it('should create a grade successfully', async () => {
      const request: GradeRequest = {
        studentId: 'S001',
        studentName: 'John Doe',
        subject: 'Math',
        score: 85,
        weight: 50,
        category: 'Exam',
        latitude: -25.4284,
        longitude: -49.2733
      };

      const response: Grade = {
        id: '123',
        ...request,
        createdAt: '2024-01-01T00:00:00',
        updatedAt: '2024-01-01T00:00:00',
        isPassing: true,
        weightedScore: 42.5,
        letterGrade: 'B'
      };

      mock.onPost('/api/grades').reply(200, response);

      const result = await gradeService.createGrade(request);
      expect(result).toEqual(response);
    });

    it('should handle errors when creating a grade', async () => {
      const request: GradeRequest = {
        studentId: 'S001',
        studentName: 'John Doe',
        subject: 'Math',
        score: 85
      };

      mock.onPost('/api/grades').reply(400, { message: 'Invalid data' });

      await expect(gradeService.createGrade(request)).rejects.toThrow();
    });
  });

  describe('getAllGrades', () => {
    it('should fetch all grades', async () => {
      const grades: Grade[] = [
        {
          id: '1',
          studentId: 'S001',
          studentName: 'John',
          subject: 'Math',
          score: 85
        },
        {
          id: '2',
          studentId: 'S002',
          studentName: 'Jane',
          subject: 'Science',
          score: 90
        }
      ];

      mock.onGet('/api/grades').reply(200, grades);

      const result = await gradeService.getAllGrades();
      expect(result).toEqual(grades);
      expect(result).toHaveLength(2);
    });
  });

  describe('filterGrades', () => {
    it('should filter grades by score range', async () => {
      const filter = {
        minScore: 80,
        maxScore: 90
      };

      const filteredGrades: Grade[] = [
        {
          id: '1',
          studentId: 'S001',
          studentName: 'John',
          subject: 'Math',
          score: 85
        }
      ];

      mock.onPost('/api/grades/filter').reply(200, filteredGrades);

      const result = await gradeService.filterGrades(filter);
      expect(result).toEqual(filteredGrades);
    });
  });
});

describe('systemService', () => {
  let mock: MockAdapter;

  beforeEach(() => {
    mock = new MockAdapter(axios);
  });

  afterEach(() => {
    mock.restore();
  });

  describe('getSystemInfo', () => {
    it('should fetch system information with Java version', async () => {
      const systemInfo = {
        applicationName: 'grade-calculator-kotlin',
        version: '1.0.0',
        javaVersion: '17.0.9',
        javaVendor: 'Oracle Corporation',
        kotlinVersion: '1.9.20',
        springBootVersion: '3.2.0',
        environment: 'development',
        uptime: 12345678,
        timestamp: '2024-01-01T00:00:00'
      };

      mock.onGet('/api/system/info').reply(200, systemInfo);

      const result = await systemService.getSystemInfo();
      expect(result.javaVersion).toBe('17.0.9');
      expect(result.kotlinVersion).toBe('1.9.20');
    });
  });

  describe('isBackendAvailable', () => {
    it('should return true when backend is available', async () => {
      mock.onGet('/api/system/health').reply(200, { status: 'UP' });

      const result = await isBackendAvailable();
      expect(result).toBe(true);
    });

    it('should return false when backend is unavailable', async () => {
      mock.onGet('/api/system/health').reply(500);

      const result = await isBackendAvailable();
      expect(result).toBe(false);
    });
  });
});
```

### Footer.test.tsx
**Path**: `frontend/src/components/__tests__/Footer.test.tsx`

```typescript
import { render, screen, waitFor } from '@testing-library/react';
import Footer from '../Footer';
import { systemService } from '../../services/gradeService';

jest.mock('../../services/gradeService');

describe('Footer', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('should display Java version when connected', async () => {
    (systemService.getSystemInfo as jest.Mock).mockResolvedValue({
      javaVersion: '17.0.9',
      kotlinVersion: '1.9.20',
      springBootVersion: '3.2.0',
      uptime: 12345678,
      environment: 'development'
    });

    (systemService.healthCheck as jest.Mock).mockResolvedValue({ status: 'UP' });

    render(<Footer />);

    await waitFor(() => {
      expect(screen.getByText(/Java:/)).toBeInTheDocument();
      expect(screen.getByText(/17.0.9/)).toBeInTheDocument();
    });
  });

  it('should display disconnection message when backend is unavailable', async () => {
    (systemService.healthCheck as jest.Mock).mockRejectedValue(new Error('Network error'));

    render(<Footer />);

    await waitFor(() => {
      expect(screen.getByText(/Temporalmente sin conexión con el servidor/)).toBeInTheDocument();
      expect(screen.getByText(/Disculpe los inconvenientes/)).toBeInTheDocument();
    });
  });

  it('should show online indicator when connected', async () => {
    (systemService.getSystemInfo as jest.Mock).mockResolvedValue({
      javaVersion: '17.0.9',
      kotlinVersion: '1.9.20',
      springBootVersion: '3.2.0',
      uptime: 12345678,
      environment: 'development'
    });

    (systemService.healthCheck as jest.Mock).mockResolvedValue({ status: 'UP' });

    render(<Footer />);

    await waitFor(() => {
      const indicator = document.querySelector('.status-indicator.online');
      expect(indicator).toBeInTheDocument();
    });
  });
});
```

CONTINÚA EN EL PRÓXIMO ARCHIVO...
