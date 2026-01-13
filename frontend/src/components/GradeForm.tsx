import React, { useState } from 'react';
import { GradeRequest, CATEGORIES } from '../types/Grade';
import { useGeolocation } from '../hooks/useGeolocation';

interface GradeFormProps {
  onSubmit: (grade: GradeRequest) => void;
  initialData?: GradeRequest;
  isEditing?: boolean;
}

const GradeForm: React.FC<GradeFormProps> = ({ onSubmit, initialData, isEditing = false }) => {
  const geolocation = useGeolocation();
  
  const [formData, setFormData] = useState<GradeRequest>(
    initialData || {
      studentId: '',
      studentName: '',
      subject: '',
      score: 0,
      weight: 100,
      category: 'Exam',
      latitude: geolocation.latitude || undefined,
      longitude: geolocation.longitude || undefined,
    }
  );

  const [errors, setErrors] = useState<Record<string, string>>({});
  const [useCurrentLocation, setUseCurrentLocation] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: name === 'score' || name === 'weight' || name === 'latitude' || name === 'longitude' 
        ? parseFloat(value) || 0 
        : value,
    }));
    
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }));
    }
  };

  const handleUseCurrentLocation = () => {
    if (!geolocation.loading && !geolocation.error) {
      setFormData((prev) => ({
        ...prev,
        latitude: geolocation.latitude || undefined,
        longitude: geolocation.longitude || undefined,
      }));
      setUseCurrentLocation(true);
    }
  };

  const validate = (): boolean => {
    const newErrors: Record<string, string> = {};

    if (!formData.studentId.trim()) {
      newErrors.studentId = 'Student ID is required';
    }
    if (!formData.studentName.trim()) {
      newErrors.studentName = 'Student name is required';
    }
    if (!formData.subject.trim()) {
      newErrors.subject = 'Subject is required';
    }
    if (formData.score < 0 || formData.score > 100) {
      newErrors.score = 'Score must be between 0 and 100';
    }
    if (formData.weight && (formData.weight < 0 || formData.weight > 100)) {
      newErrors.weight = 'Weight must be between 0 and 100';
    }
    if (formData.latitude !== undefined && (formData.latitude < -90 || formData.latitude > 90)) {
      newErrors.latitude = 'Latitude must be between -90 and 90';
    }
    if (formData.longitude !== undefined && (formData.longitude < -180 || formData.longitude > 180)) {
      newErrors.longitude = 'Longitude must be between -180 and 180';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (validate()) {
      onSubmit(formData);
      if (!isEditing) {
        setFormData({
          studentId: '',
          studentName: '',
          subject: '',
          score: 0,
          weight: 100,
          category: 'Exam',
          latitude: geolocation.latitude || undefined,
          longitude: geolocation.longitude || undefined,
        });
        setUseCurrentLocation(false);
      }
    }
  };

  return (
    <form onSubmit={handleSubmit} className="grade-form">
      <div className="form-group">
        <label htmlFor="studentId">Student ID *</label>
        <input
          type="text"
          id="studentId"
          name="studentId"
          value={formData.studentId}
          onChange={handleChange}
          className={errors.studentId ? 'error' : ''}
        />
        {errors.studentId && <span className="error-message">{errors.studentId}</span>}
      </div>

      <div className="form-group">
        <label htmlFor="studentName">Student Name *</label>
        <input
          type="text"
          id="studentName"
          name="studentName"
          value={formData.studentName}
          onChange={handleChange}
          className={errors.studentName ? 'error' : ''}
        />
        {errors.studentName && <span className="error-message">{errors.studentName}</span>}
      </div>

      <div className="form-group">
        <label htmlFor="subject">Subject *</label>
        <input
          type="text"
          id="subject"
          name="subject"
          value={formData.subject}
          onChange={handleChange}
          className={errors.subject ? 'error' : ''}
        />
        {errors.subject && <span className="error-message">{errors.subject}</span>}
      </div>

      <div className="form-group">
        <label htmlFor="score">Score (0-100) *</label>
        <input
          type="number"
          id="score"
          name="score"
          min="0"
          max="100"
          step="0.1"
          value={formData.score}
          onChange={handleChange}
          className={errors.score ? 'error' : ''}
        />
        {errors.score && <span className="error-message">{errors.score}</span>}
      </div>

      <div className="form-group">
        <label htmlFor="weight">Weight (%)</label>
        <input
          type="number"
          id="weight"
          name="weight"
          min="0"
          max="100"
          step="1"
          value={formData.weight}
          onChange={handleChange}
          className={errors.weight ? 'error' : ''}
        />
        {errors.weight && <span className="error-message">{errors.weight}</span>}
      </div>

      <div className="form-group">
        <label htmlFor="category">Category</label>
        <select
          id="category"
          name="category"
          value={formData.category}
          onChange={handleChange}
        >
          {CATEGORIES.map(cat => (
            <option key={cat} value={cat}>{cat}</option>
          ))}
        </select>
      </div>

      <div className="form-group location-group">
        <label>Location (Optional)</label>
        <div className="location-controls">
          <button
            type="button"
            onClick={handleUseCurrentLocation}
            className="btn btn-secondary btn-sm"
            disabled={geolocation.loading || !!geolocation.error}
          >
            {geolocation.loading ? 'Loading...' : '📍 Use Current Location'}
          </button>
          {geolocation.error && (
            <span className="error-message">{geolocation.error}</span>
          )}
          {useCurrentLocation && geolocation.latitude && geolocation.longitude && (
            <span className="location-info">
              📍 {geolocation.latitude.toFixed(4)}, {geolocation.longitude.toFixed(4)}
            </span>
          )}
        </div>
      </div>

      <div className="form-group">
        <label htmlFor="latitude">Latitude</label>
        <input
          type="number"
          id="latitude"
          name="latitude"
          min="-90"
          max="90"
          step="0.0001"
          value={formData.latitude || ''}
          onChange={handleChange}
          className={errors.latitude ? 'error' : ''}
          placeholder="-90 to 90"
        />
        {errors.latitude && <span className="error-message">{errors.latitude}</span>}
      </div>

      <div className="form-group">
        <label htmlFor="longitude">Longitude</label>
        <input
          type="number"
          id="longitude"
          name="longitude"
          min="-180"
          max="180"
          step="0.0001"
          value={formData.longitude || ''}
          onChange={handleChange}
          className={errors.longitude ? 'error' : ''}
          placeholder="-180 to 180"
        />
        {errors.longitude && <span className="error-message">{errors.longitude}</span>}
      </div>

      <button type="submit" className="btn btn-primary">
        {isEditing ? 'Update Grade' : 'Add Grade'}
      </button>
    </form>
  );
};

export default GradeForm;
