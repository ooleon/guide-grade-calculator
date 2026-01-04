# 🚀 QUICKSTART GUIDE - Grade Calculator Kotlin

## 📦 Contenido del Proyecto

Este ZIP contiene la **estructura completa** de la aplicación con:

### ✅ Archivos Completos (Listos para usar):
1. **Backend Base:**
   - ✅ Domain Layer (Grade, Location, GradeFilter, Excepciones)
   - ✅ Application Layer (GradeService con logging)
   - ✅ Puertos (interfaces de entrada/salida)
   - ✅ Entidad JPA con PostGIS
   - ✅ Repositorio JPA con queries geográficas
   - ✅ build.gradle.kts
   - ✅ application.yml
   - ✅ log4j2.xml
   - ✅ docker-compose.yml (PostgreSQL + Monitoring)
   - ✅ Scripts SQL de inicialización

2. **Frontend Completo:**
   - ✅ package.json
   - ✅ Types TypeScript
   - ✅ Services (gradeService con manejo de errores)
   - ✅ Hooks (useGeolocation, useSystemInfo)
   - ✅ Components (GradeForm, GradeList, FilterPanel, Footer)
   - ✅ App.css (estilos completos)

3. **Documentación:**
   - ✅ README.md
   - ✅ INSTALLATION_GUIDE.md
   - ✅ FRONTEND_COMPLETE.md
   - ✅ BACKEND_TESTS.md
   - ✅ REMAINING_FILES_PART1.md

### 📝 Archivos que debes CREAR (siguiendo las guías):

#### Backend:
1. **Mappers y Adaptadores** → Ver `REMAINING_FILES_PART1.md`:
   - GradeEntityMapper.kt
   - GradeRepositoryAdapter.kt
   - GradeSpecifications.kt
   - GradeDtoMapper.kt

2. **Controllers y DTOs** → Ver `INSTALLATION_GUIDE.md`:
   - GradeRequest.kt, GradeResponse.kt, etc.
   - GradeController.kt
   - SystemController.kt
   - GlobalExceptionHandler.kt

3. **Configuración** → Ver `INSTALLATION_GUIDE.md`:
   - SwaggerConfig.kt
   - CorsConfig.kt
   - GradeCalculatorApplication.kt (Main)

#### Frontend:
1. **Componentes** → Ver `FRONTEND_COMPLETE.md`:
   - App.tsx
   - AverageCalculator.tsx

2. **Archivos Base** → Ver `FRONTEND_BASIC_FILES.md`:
   - index.tsx
   - index.css
   - index.html
   - .env

## 🎯 PASOS RÁPIDOS (5 minutos)

### 1. Descomprimir y navegar
```bash
unzip grade-calculator-kotlin.zip
cd grade-calculator-kotlin
```

### 2. Crear archivos faltantes del Backend

**Opción A - Copiar de las guías:**
1. Abre `INSTALLATION_GUIDE.md`
2. Copia los archivos de código ahí mostrados
3. Pega en las rutas indicadas

**Opción B - Crear manualmente siguiendo la estructura:**
```bash
# Los archivos están documentados con su contenido completo en:
# - INSTALLATION_GUIDE.md (Controllers, DTOs, Config)
# - REMAINING_FILES_PART1.md (Mappers, Adapters)
```

### 3. Crear archivos faltantes del Frontend

Sigue `FRONTEND_COMPLETE.md` y `FRONTEND_BASIC_FILES.md`:
```bash
cd frontend/src
# Crear App.tsx, AverageCalculator.tsx, index.tsx, etc.
```

### 4. Iniciar PostgreSQL
```bash
cd backend
docker-compose up -d postgres
```

### 5. Compilar y ejecutar Backend
```bash
cd backend
./gradlew bootRun
```

Accede a:
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console

### 6. Instalar y ejecutar Frontend
```bash
cd frontend
npm install
npm start
```

Accede a:
- Frontend: http://localhost:3000

## 🧪 Ejecutar Tests

### Backend:
```bash
cd backend
./gradlew test
./gradlew integrationTest
```

### Frontend:
```bash
cd frontend
npm test
npm run test:coverage
```

## 📊 Funcionalidades Implementadas

### ✅ Backend:
- CRUD completo de calificaciones
- Geolocalización con PostGIS (búsqueda por proximidad)
- Filtros avanzados:
  - Por categoría
  - Por rango de score (min-max)
  - Por rango de weight (min-max)
  - Por rango de fechas (createdAt, updatedAt)
  - Por ubicación y radio
- Cálculo de promedios (simple y ponderado)
- Logging con Log4j2
- Swagger/OpenAPI
- Endpoint `/api/system/info` (versión Java, Kotlin, uptime)
- Health check `/api/system/health`
- Observabilidad (Prometheus, Datadog, New Relic, ELK, Graylog)

### ✅ Frontend:
- Formulario con validación y geolocalización
- Lista de calificaciones con información completa
- Panel de filtros avanzados
- Calculadora de promedios
- Footer con:
  - Versión de Java cuando está conectado
  - Mensaje de desconexión cuando no hay backend
  - Indicador visual de estado (online/offline)
- Responsive design

## 🔍 Verificación Rápida

### 1. Backend funcionando:
```bash
curl http://localhost:8080/api/system/health
# Debe retornar: {"status":"UP"}

curl http://localhost:8080/api/system/info
# Debe retornar JSON con javaVersion, kotlinVersion, etc.
```

### 2. Frontend funcionando:
- Abre http://localhost:3000
- Verifica el footer: debe mostrar versión de Java
- Prueba crear una calificación
- Usa el botón "📍 Use Current Location"

### 3. Geolocalización:
```bash
curl -X POST http://localhost:8080/api/grades \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": "S001",
    "studentName": "Juan Pérez",
    "subject": "Math",
    "score": 85,
    "latitude": -25.4284,
    "longitude": -49.2733
  }'
```

### 4. Búsqueda por proximidad:
```bash
curl "http://localhost:8080/api/grades/nearby?lat=-25.4284&lon=-49.2733&radiusKm=10"
```

### 5. Filtros:
```bash
curl -X POST http://localhost:8080/api/grades/filter \
  -H "Content-Type: application/json" \
  -d '{
    "minScore": 70,
    "maxScore": 90,
    "category": "Exam"
  }'
```

## 📁 Estructura Final

```
grade-calculator-kotlin/
├── README.md
├── INSTALLATION_GUIDE.md         ← Instrucciones completas
├── FRONTEND_COMPLETE.md          ← Código del frontend
├── BACKEND_TESTS.md              ← Tests del backend
├── REMAINING_FILES_PART1.md      ← Mappers y adaptadores
├── backend/
│   ├── build.gradle.kts          ✅ Completo
│   ├── docker-compose.yml        ✅ Completo
│   └── src/
│       ├── main/
│       │   ├── kotlin/com/gradecalculator/
│       │   │   ├── domain/       ✅ Completo
│       │   │   ├── application/  ✅ Completo
│       │   │   ├── infrastructure/
│       │   │   │   ├── persistence/
│       │   │   │   │   ├── entity/      ✅ Completo
│       │   │   │   │   ├── repository/  ✅ Completo
│       │   │   │   │   ├── mapper/      📝 Crear (ver guía)
│       │   │   │   │   └── adapter/     📝 Crear (ver guía)
│       │   │   │   └── web/
│       │   │   │       ├── controller/  📝 Crear (ver guía)
│       │   │   │       ├── dto/         📝 Crear (ver guía)
│       │   │   │       └── mapper/      📝 Crear (ver guía)
│       │   │   └── config/              📝 Crear (ver guía)
│       │   └── resources/
│       │       ├── application.yml      ✅ Completo
│       │       └── log4j2.xml           ✅ Completo
│       └── test/                        📝 Ver BACKEND_TESTS.md
└── frontend/
    ├── package.json                     ✅ Completo
    ├── public/
    │   └── index.html                   📝 Crear (ver guía)
    └── src/
        ├── types/                       ✅ Completo
        ├── services/                    ✅ Completo
        ├── hooks/                       ✅ Completo
        ├── components/                  ✅ Completo (algunos)
        │   ├── GradeForm.tsx            ✅
        │   ├── GradeList.tsx            ✅
        │   ├── FilterPanel.tsx          ✅
        │   ├── Footer.tsx               ✅
        │   └── AverageCalculator.tsx    📝 Crear (ver guía)
        ├── App.tsx                      📝 Crear (ver guía)
        ├── App.css                      ✅ Completo
        ├── index.tsx                    📝 Crear (ver guía)
        └── index.css                    📝 Crear (ver guía)
```

## 🆘 Solución de Problemas

### Backend no inicia:
```bash
# Verificar Java
java -version  # Debe ser 17+

# Verificar PostgreSQL
docker ps  # Debe mostrar postgres corriendo

# Ver logs
./gradlew bootRun --debug
```

### Frontend no inicia:
```bash
# Limpiar y reinstalar
rm -rf node_modules package-lock.json
npm install

# Verificar puerto
lsof -i :3000  # Si está ocupado, cambiar puerto
```

### Footer no muestra versión Java:
- Verifica que el backend esté corriendo
- Abre DevTools del navegador y revisa la consola
- Verifica la URL en `.env`: `REACT_APP_API_URL=http://localhost:8080/api`

## 📚 Documentos de Referencia

1. **INSTALLATION_GUIDE.md** - Instrucciones paso a paso con código completo
2. **FRONTEND_COMPLETE.md** - Todo el código del frontend
3. **BACKEND_TESTS.md** - Tests unitarios e integración
4. **REMAINING_FILES_PART1.md** - Mappers y adaptadores
5. **FRONTEND_BASIC_FILES.md** - Archivos básicos de configuración

## 🎓 Siguiente Nivel

Una vez funcionando, puedes:
1. Configurar monitoring completo (Grafana, Prometheus)
2. Agregar autenticación/autorización
3. Migrar a base de datos productiva
4. Agregar más tests
5. Dockerizar completamente la aplicación

## ✉️ Soporte

Si encuentras problemas:
1. Revisa los documentos .md incluidos
2. Verifica los logs del backend y frontend
3. Consulta la documentación de Swagger en `/swagger-ui.html`

¡Feliz codificación! 🚀
