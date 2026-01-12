import React from 'react';
import { Grade } from '../types/Grade';
import { format } from 'date-fns';

interface GradeListProps {
  grades: Grade[];
  onDelete: (id: string) => void;
  onEdit?: (grade: Grade) => void;
}

const GradeList: React.FC<GradeListProps> = ({ grades, onDelete, onEdit }) => {
  const getGradeClass = (score: number): string => {
    if (score >= 90) return 'grade-a';
    if (score >= 80) return 'grade-b';
    if (score >= 70) return 'grade-c';
    if (score >= 60) return 'grade-d';
    return 'grade-f';
  };

  const formatDate = (dateString?: string): string => {
    if (!dateString) return 'N/A';
    try {
      return format(new Date(dateString), 'MMM dd, yyyy HH:mm');
    } catch {
      return 'Invalid date';
    }
  };

  const formatLocation = (lat?: number, lon?: number): string => {
    if (lat === undefined || lon === undefined) return 'N/A';
    return `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
  };

  if (grades.length === 0) {
    return (
      <div className="no-grades">
        <p>📚 No grades found. Add your first grade above!</p>
      </div>
    );
  }

  return (
    <div className="grade-list">
      <div className="table-container">
        <table className="grade-table">
          <thead>
            <tr>
              <th>Student ID</th>
              <th>Student Name</th>
              <th>Subject</th>
              <th>Category</th>
              <th>Score</th>
              <th>Weight</th>
              <th>Letter</th>
              <th>Status</th>
              <th>Location</th>
              <th>Created</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {grades.map((grade) => (
              <tr key={grade.id}>
                <td className="student-id">{grade.studentId}</td>
                <td className="student-name">{grade.studentName}</td>
                <td>{grade.subject}</td>
                <td>
                  <span className={`category-badge ${grade.category?.toLowerCase()}`}>
                    {grade.category || 'N/A'}
                  </span>
                </td>
                <td>
                  <span className={`score ${getGradeClass(grade.score)}`}>
                    {grade.score.toFixed(1)}
                  </span>
                </td>
                <td>{grade.weight ? `${grade.weight}%` : 'N/A'}</td>
                <td>
                  <span className={`letter-grade ${getGradeClass(grade.score)}`}>
                    {grade.letterGrade || 'N/A'}
                  </span>
                </td>
                <td>
                  <span className={`status ${grade.isPassing ? 'passing' : 'failing'}`}>
                    {grade.isPassing ? '✓ Pass' : '✗ Fail'}
                  </span>
                </td>
                <td className="location-cell">
                  {grade.latitude && grade.longitude ? (
                    <span className="location-info" title={`Lat: ${grade.latitude}, Lon: ${grade.longitude}`}>
                      📍 {formatLocation(grade.latitude, grade.longitude)}
                    </span>
                  ) : (
                    <span className="no-location">—</span>
                  )}
                </td>
                <td className="date-cell">
                  <span title={formatDate(grade.createdAt)}>
                    {formatDate(grade.createdAt)}
                  </span>
                </td>
                <td className="actions">
                  {onEdit && (
                    <button
                      onClick={() => onEdit(grade)}
                      className="btn btn-sm btn-edit"
                      title="Edit"
                      aria-label="Edit grade"
                    >
                      ✎
                    </button>
                  )}
                  <button
                    onClick={() => grade.id && onDelete(grade.id)}
                    className="btn btn-sm btn-delete"
                    title="Delete"
                    aria-label="Delete grade"
                  >
                    🗑
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="table-summary">
        <p>
          Showing <strong>{grades.length}</strong> grade{grades.length !== 1 ? 's' : ''}
        </p>
      </div>
    </div>
  );
};

export default GradeList;
