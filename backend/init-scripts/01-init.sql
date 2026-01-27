-- Habilitar extensión PostGIS
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS postgis_topology;

-- Verificar instalación
SELECT PostGIS_version();

-- Crear índices espaciales
CREATE INDEX IF NOT EXISTS idx_grades_location ON grades USING GIST(location);

-- Función auxiliar para calcular distancia
CREATE OR REPLACE FUNCTION calculate_distance_km(
    lat1 DOUBLE PRECISION,
    lon1 DOUBLE PRECISION,
    lat2 DOUBLE PRECISION,
    lon2 DOUBLE PRECISION
) RETURNS DOUBLE PRECISION AS $$
BEGIN
    RETURN ST_Distance(
        ST_MakePoint(lon1, lat1)::geography,
        ST_MakePoint(lon2, lat2)::geography
    ) / 1000.0; -- Convertir metros a kilómetros
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Vista para calificaciones con información geográfica
CREATE OR REPLACE VIEW grades_with_location AS
SELECT 
    g.*,
    ST_AsText(g.location) as location_text,
    ST_X(g.location::geometry) as calculated_lon,
    ST_Y(g.location::geometry) as calculated_lat
FROM grades g
WHERE g.location IS NOT NULL;

-- Índices adicionales para mejorar performance
CREATE INDEX IF NOT EXISTS idx_grades_student_id ON grades(student_id);
CREATE INDEX IF NOT EXISTS idx_grades_category ON grades(category);
CREATE INDEX IF NOT EXISTS idx_grades_score ON grades(score);
CREATE INDEX IF NOT EXISTS idx_grades_weight ON grades(weight);
CREATE INDEX IF NOT EXISTS idx_grades_created_at ON grades(created_at);
CREATE INDEX IF NOT EXISTS idx_grades_updated_at ON grades(updated_at);

-- Índice compuesto para filtros comunes
CREATE INDEX IF NOT EXISTS idx_grades_student_subject ON grades(student_id, subject);
CREATE INDEX IF NOT EXISTS idx_grades_category_score ON grades(category, score);
