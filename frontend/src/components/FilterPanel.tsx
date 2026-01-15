import React, { useState } from 'react';
import { GradeFilterRequest, CATEGORIES } from '../types/Grade';

interface FilterPanelProps {
  onFilter: (filter: GradeFilterRequest) => void;
  onClear: () => void;
}

const FilterPanel: React.FC<FilterPanelProps> = ({ onFilter, onClear }) => {
  const [filters, setFilters] = useState<GradeFilterRequest>({});
  const [showAdvanced, setShowAdvanced] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFilters(prev => ({
      ...prev,
      [name]: value === '' ? undefined : 
              (name.includes('Score') || name.includes('Weight') || name.includes('radius')) 
                ? parseFloat(value) 
                : value
    }));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onFilter(filters);
  };

  const handleClear = () => {
    setFilters({});
    onClear();
  };

  const hasActiveFilters = Object.values(filters).some(v => v !== undefined);

  return (
    <div className="filter-panel">
      <div className="filter-header">
        <h3>🔍 Filters</h3>
        <button
          type="button"
          className="btn btn-sm btn-secondary"
          onClick={() => setShowAdvanced(!showAdvanced)}
        >
          {showAdvanced ? 'Simple' : 'Advanced'}
        </button>
      </div>

      <form onSubmit={handleSubmit} className="filter-form">
        {/* Basic Filters */}
        <div className="filter-row">
          <div className="form-group">
            <label htmlFor="studentId">Student ID</label>
            <input
              type="text"
              id="studentId"
              name="studentId"
              value={filters.studentId || ''}
              onChange={handleChange}
              placeholder="Filter by student"
            />
          </div>

          <div className="form-group">
            <label htmlFor="category">Category</label>
            <select
              id="category"
              name="category"
              value={filters.category || ''}
              onChange={handleChange}
            >
              <option value="">All Categories</option>
              {CATEGORIES.map(cat => (
                <option key={cat} value={cat}>{cat}</option>
              ))}
            </select>
          </div>
        </div>

        {/* Advanced Filters */}
        {showAdvanced && (
          <>
            <div className="filter-row">
              <div className="form-group">
                <label htmlFor="minScore">Min Score</label>
                <input
                  type="number"
                  id="minScore"
                  name="minScore"
                  min="0"
                  max="100"
                  step="0.1"
                  value={filters.minScore || ''}
                  onChange={handleChange}
                  placeholder="0"
                />
              </div>

              <div className="form-group">
                <label htmlFor="maxScore">Max Score</label>
                <input
                  type="number"
                  id="maxScore"
                  name="maxScore"
                  min="0"
                  max="100"
                  step="0.1"
                  value={filters.maxScore || ''}
                  onChange={handleChange}
                  placeholder="100"
                />
              </div>
            </div>

            <div className="filter-row">
              <div className="form-group">
                <label htmlFor="minWeight">Min Weight</label>
                <input
                  type="number"
                  id="minWeight"
                  name="minWeight"
                  min="0"
                  max="100"
                  value={filters.minWeight || ''}
                  onChange={handleChange}
                  placeholder="0"
                />
              </div>

              <div className="form-group">
                <label htmlFor="maxWeight">Max Weight</label>
                <input
                  type="number"
                  id="maxWeight"
                  name="maxWeight"
                  min="0"
                  max="100"
                  value={filters.maxWeight || ''}
                  onChange={handleChange}
                  placeholder="100"
                />
              </div>
            </div>

            <div className="filter-row">
              <div className="form-group">
                <label htmlFor="startDate">Start Date</label>
                <input
                  type="datetime-local"
                  id="startDate"
                  name="startDate"
                  value={filters.startDate || ''}
                  onChange={handleChange}
                />
              </div>

              <div className="form-group">
                <label htmlFor="endDate">End Date</label>
                <input
                  type="datetime-local"
                  id="endDate"
                  name="endDate"
                  value={filters.endDate || ''}
                  onChange={handleChange}
                />
              </div>
            </div>

            <div className="filter-section">
              <h4>Location Filter</h4>
              <div className="filter-row">
                <div className="form-group">
                  <label htmlFor="latitude">Latitude</label>
                  <input
                    type="number"
                    id="latitude"
                    name="latitude"
                    min="-90"
                    max="90"
                    step="0.0001"
                    value={filters.latitude || ''}
                    onChange={handleChange}
                    placeholder="e.g., -25.4284"
                  />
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
                    value={filters.longitude || ''}
                    onChange={handleChange}
                    placeholder="e.g., -49.2733"
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="radiusKm">Radius (km)</label>
                  <input
                    type="number"
                    id="radiusKm"
                    name="radiusKm"
                    min="0"
                    step="0.1"
                    value={filters.radiusKm || ''}
                    onChange={handleChange}
                    placeholder="10"
                  />
                </div>
              </div>
            </div>
          </>
        )}

        <div className="filter-actions">
          <button type="submit" className="btn btn-primary">
            Apply Filters
          </button>
          {hasActiveFilters && (
            <button 
              type="button" 
              className="btn btn-secondary"
              onClick={handleClear}
            >
              Clear All
            </button>
          )}
        </div>

        {hasActiveFilters && (
          <div className="active-filters">
            <span className="filter-badge">
              {Object.entries(filters).filter(([_, v]) => v !== undefined).length} active filter(s)
            </span>
          </div>
        )}
      </form>
    </div>
  );
};

export default FilterPanel;
