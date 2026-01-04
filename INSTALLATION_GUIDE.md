# GUÍA DE INSTALACIÓN COMPLETA
## Grade Calculator App - Kotlin Edition

## ⚠️ ESTADO DEL PROYECTO

Este ZIP contiene la **estructura base completa** del proyecto. Para hacerlo funcional, necesitas completar los archivos marcados abajo.

### ✅ Archivos Incluidos (Completos):
- ✅ README.md
- ✅ build.gradle.kts
- ✅ application.yml
- ✅ log4j2.xml
- ✅ docker-compose.yml
- ✅ Domain Layer (Grade, Location, GradeFilter)
- ✅ Application Layer (GradeService)
- ✅ Excepciones de dominio
- ✅ Puertos (interfaces)
- ✅ Entidad JPA (GradeEntity)
- ✅ Repositorio JPA (JpaGradeRepository)
- ✅ Scripts SQL de inicialización

### 📝 Archivos que DEBES CREAR:

#### 1. BACKEND - Infrastructure Layer

**A. DTOs** (`backend/src/main/kotlin/com/gradecalculator/infrastructure/web/dto/`)

Crea `GradeRequest.kt`:
```kotlin
package com.gradecalculator.infrastructure.web.dto

import jakarta.validation.constraints.*
import java.time.LocalDateTime

data class GradeRequest(
    @field:NotBlank(message = "Student ID is required")
    val studentId: String,
    
    @field:NotBlank(message = "Student name is required")
    val studentName: String,
    
    @field:NotBlank(message = "Subject is required")
    val subject: String,
    
    @field:NotNull
    @field:Min(0)
    @field:Max(100)
    val score: Double,
    
    @field:Min(0)
    @field:Max(100)
    val weight: Double? = null,
    
    val category: String? = null,
    
    @field:Min(-90)
    @field:Max(90)
    val latitude: Double? = null,
    
    @field:Min(-180)
    @field:Max(180)
    val longitude: Double? = null
)

data class GradeResponse(
    val id: String,
    val studentId: String,
    val studentName: String,
    val subject: String,
    val score: Double,
    val weight: Double?,
    val category: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val isPassing: Boolean,
    val weightedScore: Double,
    val letterGrade: String
)

data class GradeFilterRequest(
    val studentId: String? = null,
    val category: String? = null,
    val minScore: Double? = null,
    val maxScore: Double? = null,
    val minWeight: Double? = null,
    val maxWeight: Double? = null,
    val startDate: LocalDateTime? = null,
    val endDate: LocalDateTime? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusKm: Double? = null
)

data class AverageResponse(
    val studentId: String,
    val simpleAverage: Double,
    val weightedAverage: Double,
    val totalGrades: Int,
    val letterGrade: String,
    val isPassing: Boolean
)

data class SystemInfoResponse(
    val applicationName: String,
    val version: String,
    val javaVersion: String,
    val javaVendor: String,
    val kotlinVersion: String,
    val springBootVersion: String,
    val environment: String,
    val uptime: Long,
    val timestamp: LocalDateTime
)
```

**B. Controllers** (`backend/src/main/kotlin/com/gradecalculator/infrastructure/web/controller/`)

Crea `GradeController.kt`:
```kotlin
package com.gradecalculator.infrastructure.web.controller

import com.gradecalculator.domain.model.*
import com.gradecalculator.domain.port.`in`.GradeUseCase
import com.gradecalculator.infrastructure.web.dto.*
import com.gradecalculator.infrastructure.web.mapper.GradeDtoMapper
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/grades")
@CrossOrigin(origins = ["\${cors.allowed-origins}"])
@Tag(name = "Grades", description = "Grade management API")
class GradeController(
    private val gradeUseCase: GradeUseCase,
    private val mapper: GradeDtoMapper
) {
    private val logger = LogManager.getLogger(GradeController::class.java)
    
    @PostMapping
    @Operation(summary = "Create a new grade")
    fun createGrade(@Valid @RequestBody request: GradeRequest): ResponseEntity<GradeResponse> {
        logger.info("Creating grade for student: ${request.studentId}")
        val grade = mapper.toDomain(request)
        val created = gradeUseCase.createGrade(grade)
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created))
    }
    
    @GetMapping
    @Operation(summary = "Get all grades")
    fun getAllGrades(): ResponseEntity<List<GradeResponse>> {
        val grades = gradeUseCase.getAllGrades().map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get grade by ID")
    fun getGradeById(@PathVariable id: String): ResponseEntity<GradeResponse> {
        val grade = gradeUseCase.getGradeById(id)
        return ResponseEntity.ok(mapper.toResponse(grade))
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update grade")
    fun updateGrade(
        @PathVariable id: String,
        @Valid @RequestBody request: GradeRequest
    ): ResponseEntity<GradeResponse> {
        val grade = mapper.toDomain(request)
        val updated = gradeUseCase.updateGrade(id, grade)
        return ResponseEntity.ok(mapper.toResponse(updated))
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete grade")
    fun deleteGrade(@PathVariable id: String): ResponseEntity<Void> {
        gradeUseCase.deleteGrade(id)
        return ResponseEntity.noContent().build()
    }
    
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get grades by student")
    fun getGradesByStudent(@PathVariable studentId: String): ResponseEntity<List<GradeResponse>> {
        val grades = gradeUseCase.getGradesByStudentId(studentId)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }
    
    @GetMapping("/category/{category}")
    @Operation(summary = "Get grades by category")
    fun getGradesByCategory(@PathVariable category: String): ResponseEntity<List<GradeResponse>> {
        val grades = gradeUseCase.getGradesByCategory(category)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }
    
    @PostMapping("/filter")
    @Operation(summary = "Filter grades")
    fun filterGrades(@RequestBody filterRequest: GradeFilterRequest): ResponseEntity<List<GradeResponse>> {
        val filter = mapper.toFilter(filterRequest)
        val grades = gradeUseCase.filterGrades(filter)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }
    
    @GetMapping("/nearby")
    @Operation(summary = "Find grades nearby a location")
    fun findNearby(
        @RequestParam lat: Double,
        @RequestParam lon: Double,
        @RequestParam(defaultValue = "10.0") radiusKm: Double
    ): ResponseEntity<List<GradeResponse>> {
        val location = Location(lat, lon)
        val grades = gradeUseCase.findGradesNearby(location, radiusKm)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }
    
    @GetMapping("/calculate/{studentId}")
    @Operation(summary = "Calculate student average")
    fun calculateAverage(@PathVariable studentId: String): ResponseEntity<AverageResponse> {
        val simple = gradeUseCase.calculateStudentAverage(studentId)
        val weighted = gradeUseCase.calculateWeightedAverage(studentId)
        val grades = gradeUseCase.getGradesByStudentId(studentId)
        
        val response = AverageResponse(
            studentId = studentId,
            simpleAverage = simple,
            weightedAverage = weighted,
            totalGrades = grades.size,
            letterGrade = getLetterGrade(weighted),
            isPassing = weighted >= 60.0
        )
        
        return ResponseEntity.ok(response)
    }
    
    private fun getLetterGrade(score: Double): String = when {
        score >= 90 -> "A"
        score >= 80 -> "B"
        score >= 70 -> "C"
        score >= 60 -> "D"
        else -> "F"
    }
}
```

Crea `SystemController.kt`:
```kotlin
package com.gradecalculator.infrastructure.web.controller

import com.gradecalculator.infrastructure.web.dto.SystemInfoResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.boot.info.BuildProperties
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.lang.management.ManagementFactory
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = ["\${cors.allowed-origins}"])
@Tag(name = "System", description = "System information API")
class SystemController(
    private val buildProperties: BuildProperties?
) {
    
    @GetMapping("/info")
    @Operation(summary = "Get system information")
    fun getSystemInfo(): ResponseEntity<SystemInfoResponse> {
        val runtime = Runtime.getRuntime()
        val uptime = ManagementFactory.getRuntimeMXBean().uptime
        
        val info = SystemInfoResponse(
            applicationName = buildProperties?.name ?: "grade-calculator-kotlin",
            version = buildProperties?.version ?: "1.0.0",
            javaVersion = System.getProperty("java.version"),
            javaVendor = System.getProperty("java.vendor"),
            kotlinVersion = KotlinVersion.CURRENT.toString(),
            springBootVersion = buildProperties?.get("spring-boot.version") ?: "3.2.0",
            environment = System.getProperty("spring.profiles.active") ?: "development",
            uptime = uptime,
            timestamp = LocalDateTime.now()
        )
        
        return ResponseEntity.ok(info)
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health check")
    fun healthCheck(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "UP",
            "timestamp" to LocalDateTime.now().toString()
        ))
    }
}
```

#### 2. COMPLETAR LOS MAPPERS

En `REMAINING_FILES_PART1.md` encontrarás:
- GradeEntityMapper.kt
- GradeRepositoryAdapter.kt
- GradeSpecifications.kt

#### 3. CONFIGURACIÓN

Crea estos archivos en `backend/src/main/kotlin/com/gradecalculator/config/`:

**SwaggerConfig.kt**:
```kotlin
package com.gradecalculator.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {
    
    @Bean
    fun customOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Grade Calculator API")
                    .version("1.0.0")
                    .description("API for managing student grades with geolocation")
                    .contact(
                        Contact()
                            .name("API Support")
                            .email("support@gradecalculator.com")
                    )
                    .license(
                        License()
                            .name("MIT License")
                            .url("https://opensource.org/licenses/MIT")
                    )
            )
    }
}
```

**CorsConfig.kt**:
```kotlin
package com.gradecalculator.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CorsFilter

@Configuration
class CorsConfig {
    
    @Value("\${cors.allowed-origins}")
    private lateinit var allowedOrigins: String
    
    @Bean
    fun corsFilter(): CorsFilter {
        val config = CorsConfiguration()
        config.allowedOrigins = allowedOrigins.split(",")
        config.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
        config.allowedHeaders = listOf("*")
        config.allowCredentials = true
        config.maxAge = 3600
        
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", config)
        
        return CorsFilter(source)
    }
}
```

#### 4. MAIN APPLICATION

Crea `GradeCalculatorApplication.kt` en:
`backend/src/main/kotlin/com/gradecalculator/`

```kotlin
package com.gradecalculator

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class GradeCalculatorApplication

fun main(args: Array<String>) {
    runApplication<GradeCalculatorApplication>(*args)
}
```

## 🚀 PASOS DE INSTALACIÓN

### 1. Requisitos Previos
```bash
# Java 17+
java -version

# Kotlin (incluido en Gradle)
# PostgreSQL 15+ con PostGIS
# Docker & Docker Compose
```

### 2. Iniciar Base de Datos
```bash
cd backend
docker-compose up -d postgres
```

### 3. Compilar y Ejecutar Backend
```bash
cd backend
./gradlew bootRun
```

Backend: http://localhost:8080
Swagger: http://localhost:8080/swagger-ui.html

### 4. Verificar
```bash
curl http://localhost:8080/api/system/health
curl http://localhost:8080/api/system/info
```

## 📦 PRÓXIMOS PASOS

1. Completa los archivos marcados arriba
2. Crea el frontend React (ver siguiente documento)
3. Agrega tests
4. Configura monitoring

Ver documentos adicionales para:
- Frontend completo
- Tests
- Monitoring setup
