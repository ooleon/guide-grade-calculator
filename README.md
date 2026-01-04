# Grade Calculator App - Kotlin Edition

Aplicación avanzada de calculadora de calificaciones con funcionalidades de geolocalización y observabilidad.

## 🚀 Tecnologías

### Backend
- **Lenguaje**: Kotlin 1.9
- **Framework**: Spring Boot 3.2
- **Base de Datos**: PostgreSQL 15+ con PostGIS
- **Arquitectura**: Hexagonal + Clean Architecture
- **Documentación**: Swagger/OpenAPI 3.0
- **Testing**: JUnit 5, Mockito, MockMvc
- **Logging**: Log4j2
- **Observabilidad**: 
  - Datadog APM
  - New Relic
  - Grafana + Prometheus
  - ELK Stack (Elasticsearch, Logstash, Kibana)
  - Graylog

### Frontend
- React 18 con TypeScript
- Axios
- Testing: Jest, React Testing Library

### Database
- PostgreSQL 15+
- PostGIS Extension (geolocalización)

## ⭐ Funcionalidades

### Backend
- ✅ CRUD completo de calificaciones
- ✅ Geolocalización (latitud/longitud) con PostGIS
- ✅ Filtros avanzados:
  - Por ID (mantiene los datos)
  - Por categoría
  - Por rango de score (min-max)
  - Por rango de weight (min-max)
  - Por rango de fechas (createdAt, updatedAt)
- ✅ Cálculo de promedios
- ✅ API REST documentada con Swagger
- ✅ Tests unitarios e integración
- ✅ Logging estructurado
- ✅ Métricas y observabilidad

### Frontend
- ✅ Interfaz responsive
- ✅ Filtros dinámicos
- ✅ Mapa de geolocalización
- ✅ Información de versión Java en footer
- ✅ Manejo de desconexión del servidor
- ✅ Tests de componentes

## 📁 Estructura del Proyecto

```
grade-calculator-kotlin/
├── backend/                    # Spring Boot con Kotlin
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/
│   │   │   │   └── com/gradecalculator/
│   │   │   │       ├── domain/          # Capa de dominio
│   │   │   │       ├── application/     # Casos de uso
│   │   │   │       ├── infrastructure/  # Adaptadores
│   │   │   │       └── config/          # Configuración
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── log4j2.xml
│   │   └── test/                        # Tests JUnit + Mockito
│   ├── build.gradle.kts
│   └── docker-compose.yml               # PostgreSQL + PostGIS
├── frontend/                   # React + TypeScript
│   ├── src/
│   │   ├── components/
│   │   ├── services/
│   │   ├── hooks/
│   │   └── __tests__/                  # Tests Jest
│   └── package.json
├── monitoring/                 # Configuración observabilidad
│   ├── datadog/
│   ├── grafana/
│   ├── prometheus/
│   └── elk/
└── README.md
```

## 🗄️ Base de Datos PostgreSQL

### Extensiones requeridas:
- PostGIS (funciones geográficas)

### Tabla principal:
```sql
CREATE TABLE grades (
    id VARCHAR(255) PRIMARY KEY,
    student_id VARCHAR(255) NOT NULL,
    student_name VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    score DOUBLE PRECISION NOT NULL,
    weight DOUBLE PRECISION,
    category VARCHAR(100),
    location GEOGRAPHY(POINT, 4326),  -- PostGIS point
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_grades_location ON grades USING GIST(location);
```

## 📊 Endpoints API

### CRUD Básico
- `POST /api/grades` - Crear calificación
- `GET /api/grades` - Listar todas
- `GET /api/grades/{id}` - Obtener por ID
- `PUT /api/grades/{id}` - Actualizar
- `DELETE /api/grades/{id}` - Eliminar

### Filtros Avanzados
- `GET /api/grades/filter?category={category}` - Por categoría
- `GET /api/grades/filter?minScore={min}&maxScore={max}` - Rango de score
- `GET /api/grades/filter?minWeight={min}&maxWeight={max}` - Rango de weight
- `GET /api/grades/filter?startDate={date}&endDate={date}` - Rango de fechas
- `GET /api/grades/nearby?lat={lat}&lon={lon}&radius={km}` - Por proximidad

### Información del Sistema
- `GET /api/system/info` - Versión Java, uptime, etc.
- `GET /api/system/health` - Health check

### Documentación
- `GET /swagger-ui.html` - Swagger UI
- `GET /v3/api-docs` - OpenAPI JSON

## 🧪 Testing

### Backend
```bash
./gradlew test
./gradlew integrationTest
```

**Cobertura:**
- Tests unitarios de dominio
- Tests de servicios con Mockito
- Tests de controladores con MockMvc
- Tests de validación de fechas
- Tests de repositorio con Testcontainers

### Frontend
```bash
npm test
npm run test:coverage
```

**Cobertura:**
- Tests de componentes
- Tests de conexión al backend
- Tests de manejo de errores
- Tests de versión Java

## 📈 Observabilidad

### Métricas (Prometheus + Grafana)
- Request rate, latency, errors
- JVM metrics
- Database connection pool
- Custom business metrics

### Logging (ELK + Graylog)
- Logs estructurados en JSON
- Niveles: ERROR, WARN, INFO, DEBUG
- Correlación con trace IDs

### APM (Datadog + New Relic)
- Distributed tracing
- Performance monitoring
- Error tracking

### Dashboards incluidos:
- Application Performance
- Database Performance
- Business Metrics (calificaciones por categoría, promedios, etc.)
- Error Rates & Logs

## 🚀 Inicio Rápido

### 1. Iniciar PostgreSQL
```bash
cd backend
docker-compose up -d
```

### 2. Backend
```bash
cd backend
./gradlew bootRun
```
Backend: http://localhost:8080
Swagger: http://localhost:8080/swagger-ui.html

### 3. Frontend
```bash
cd frontend
npm install
npm start
```
Frontend: http://localhost:3000

## 🔧 Configuración

### Variables de Entorno

**Backend (.env o application.yml):**
```yaml
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=gradecalculator
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

DATADOG_API_KEY=your_key
NEW_RELIC_LICENSE_KEY=your_key
```

**Frontend (.env):**
```
REACT_APP_API_URL=http://localhost:8080/api
```

## 📝 Ejemplos de Uso

### Crear calificación con geolocalización
```bash
curl -X POST http://localhost:8080/api/grades \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "S001",
    "studentName": "Juan Pérez",
    "subject": "Matemáticas",
    "score": 85.5,
    "weight": 40,
    "category": "Exam",
    "latitude": -25.4284,
    "longitude": -49.2733
  }'
```

### Filtrar por rango de score
```bash
curl "http://localhost:8080/api/grades/filter?minScore=70&maxScore=90"
```

### Buscar calificaciones cercanas
```bash
curl "http://localhost:8080/api/grades/nearby?lat=-25.4284&lon=-49.2733&radius=10"
```

## 🔍 Monitoreo

### URLs de Monitoreo
- Grafana: http://localhost:3001
- Kibana: http://localhost:5601
- Prometheus: http://localhost:9090
- Graylog: http://localhost:9000

## 🏗️ Arquitectura

La aplicación sigue **Arquitectura Hexagonal**:

```
┌─────────────────────────────────────┐
│         Domain Layer                │
│  - Entities (Grade)                 │
│  - Value Objects (Location)         │
│  - Ports (Interfaces)               │
└─────────────────────────────────────┘
            ↑         ↑
            │         │
    ┌───────┴────┐   ┌┴─────────────┐
    │ Application│   │Infrastructure│
    │  - Services│   │  - Adapters  │
    │  - Use Cases   │  - REST API  │
    └────────────┘   │  - PostgreSQL│
                     │  - Monitoring│
                     └──────────────┘
```

## 📚 Documentación Adicional

- [INSTALLATION.md](./INSTALLATION.md) - Guía de instalación detallada
- [ARCHITECTURE.md](./ARCHITECTURE.md) - Documentación de arquitectura
- [API.md](./API.md) - Documentación completa de API
- [TESTING.md](./TESTING.md) - Guía de testing
- [MONITORING.md](./MONITORING.md) - Configuración de observabilidad

## 🤝 Contribución

1. Fork el proyecto
2. Crea una rama: `git checkout -b feature/nueva-funcionalidad`
3. Commit: `git commit -am 'Agrega nueva funcionalidad'`
4. Push: `git push origin feature/nueva-funcionalidad`
5. Pull Request

## 📄 Licencia

MIT License
