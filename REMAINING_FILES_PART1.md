# ARCHIVOS RESTANTES DEL PROYECTO - GUÍA COMPLETA

Este documento contiene TODOS los archivos necesarios para completar el proyecto.
Copia cada archivo en la ubicación indicada.

## ÍNDICE DE ARCHIVOS

### BACKEND (Kotlin)
1. Infrastructure - Persistence
   - Mapper (GradeEntityMapper.kt)
   - Adapter (GradeRepositoryAdapter.kt)
   - Specifications (GradeSpecifications.kt)

2. Infrastructure - Web
   - DTOs (Requests y Responses)
   - Controllers (GradeController, SystemController)
   - Exception Handler
   - Mappers

3. Configuration
   - SwaggerConfig
   - CorsConfig
   - ObservabilityConfig
   - ApplicationConfig

4. Main Application

### FRONTEND (React + TypeScript)
1. Services
2. Components (con tests)
3. Hooks
4. Types
5. Utils

### MONITORING
1. Prometheus config
2. Grafana dashboards
3. Datadog config

### TESTS
1. Unit tests
2. Integration tests

---

## BACKEND - INFRASTRUCTURE LAYER

### 1. GradeEntityMapper.kt
**Path**: `backend/src/main/kotlin/com/gradecalculator/infrastructure/persistence/mapper/GradeEntityMapper.kt`

```kotlin
package com.gradecalculator.infrastructure.persistence.mapper

import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.Location
import com.gradecalculator.infrastructure.persistence.entity.GradeEntity
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Point
import org.locationtech.jts.geom.PrecisionModel
import org.springframework.stereotype.Component

@Component
class GradeEntityMapper {
    
    private val geometryFactory = GeometryFactory(PrecisionModel(), 4326)
    
    fun toEntity(grade: Grade): GradeEntity {
        val point = grade.location?.let { createPoint(it) }
        
        return GradeEntity(
            id = grade.id,
            studentId = grade.studentId,
            studentName = grade.studentName,
            subject = grade.subject,
            score = grade.score,
            weight = grade.weight,
            category = grade.category,
            location = point,
            latitude = grade.location?.latitude,
            longitude = grade.location?.longitude,
            createdAt = grade.createdAt,
            updatedAt = grade.updatedAt
        )
    }
    
    fun toDomain(entity: GradeEntity): Grade {
        val location = entity.location?.let {
            Location(
                latitude = it.y,
                longitude = it.x
            )
        }
        
        return Grade(
            id = entity.id,
            studentId = entity.studentId,
            studentName = entity.studentName,
            subject = entity.subject,
            score = entity.score,
            weight = entity.weight,
            category = entity.category,
            location = location,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    private fun createPoint(location: Location): Point {
        return geometryFactory.createPoint(
            Coordinate(location.longitude, location.latitude)
        )
    }
}
```

### 2. GradeRepositoryAdapter.kt
**Path**: `backend/src/main/kotlin/com/gradecalculator/infrastructure/persistence/adapter/GradeRepositoryAdapter.kt`

```kotlin
package com.gradecalculator.infrastructure.persistence.adapter

import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.GradeFilter
import com.gradecalculator.domain.model.Location
import com.gradecalculator.domain.port.out.GradeRepository
import com.gradecalculator.infrastructure.persistence.mapper.GradeEntityMapper
import com.gradecalculator.infrastructure.persistence.repository.JpaGradeRepository
import com.gradecalculator.infrastructure.persistence.specification.GradeSpecifications
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.PrecisionModel
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Component

@Component
class GradeRepositoryAdapter(
    private val jpaRepository: JpaGradeRepository,
    private val mapper: GradeEntityMapper
) : GradeRepository {
    
    private val geometryFactory = GeometryFactory(PrecisionModel(), 4326)
    
    override fun save(grade: Grade): Grade {
        val entity = mapper.toEntity(grade)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }
    
    override fun findById(id: String): Grade? {
        return jpaRepository.findById(id)
            .map { mapper.toDomain(it) }
            .orElse(null)
    }
    
    override fun findAll(): List<Grade> {
        return jpaRepository.findAll()
            .map { mapper.toDomain(it) }
    }
    
    override fun findByStudentId(studentId: String): List<Grade> {
        return jpaRepository.findByStudentId(studentId)
            .map { mapper.toDomain(it) }
    }
    
    override fun findByCategory(category: String): List<Grade> {
        return jpaRepository.findByCategory(category)
            .map { mapper.toDomain(it) }
    }
    
    override fun findByFilter(filter: GradeFilter): List<Grade> {
        var spec = Specification.where(GradeSpecifications.all())
        
        filter.studentId?.let {
            spec = spec.and(GradeSpecifications.hasStudentId(it))
        }
        
        filter.category?.let {
            spec = spec.and(GradeSpecifications.hasCategory(it))
        }
        
        if (filter.minScore != null && filter.maxScore != null) {
            spec = spec.and(GradeSpecifications.scoreInRange(filter.minScore, filter.maxScore))
        }
        
        if (filter.minWeight != null && filter.maxWeight != null) {
            spec = spec.and(GradeSpecifications.weightInRange(filter.minWeight, filter.maxWeight))
        }
        
        if (filter.startDate != null && filter.endDate != null) {
            spec = spec.and(GradeSpecifications.createdBetween(filter.startDate, filter.endDate))
        }
        
        return jpaRepository.findAll(spec)
            .map { mapper.toDomain(it) }
    }
    
    override fun findNearby(location: Location, radiusKm: Double): List<Grade> {
        val point = geometryFactory.createPoint(
            Coordinate(location.longitude, location.latitude)
        )
        val radiusMeters = radiusKm * 1000
        
        return jpaRepository.findNearbyLocation(point, radiusMeters)
            .map { mapper.toDomain(it) }
    }
    
    override fun deleteById(id: String) {
        jpaRepository.deleteById(id)
    }
    
    override fun existsById(id: String): Boolean {
        return jpaRepository.existsById(id)
    }
    
    override fun count(): Long {
        return jpaRepository.count()
    }
    
    override fun countByStudentId(studentId: String): Long {
        return jpaRepository.countByStudentId(studentId)
    }
    
    override fun countByCategory(category: String): Long {
        return jpaRepository.countByCategory(category)
    }
}
```

### 3. GradeSpecifications.kt
**Path**: `backend/src/main/kotlin/com/gradecalculator/infrastructure/persistence/specification/GradeSpecifications.kt`

```kotlin
package com.gradecalculator.infrastructure.persistence.specification

import com.gradecalculator.infrastructure.persistence.entity.GradeEntity
import org.springframework.data.jpa.domain.Specification
import java.time.LocalDateTime

object GradeSpecifications {
    
    fun all(): Specification<GradeEntity> {
        return Specification { root, _, _ -> 
            null 
        }
    }
    
    fun hasStudentId(studentId: String): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.equal(root.get<String>("studentId"), studentId)
        }
    }
    
    fun hasCategory(category: String): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.equal(root.get<String>("category"), category)
        }
    }
    
    fun scoreInRange(min: Double, max: Double): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("score"), min, max)
        }
    }
    
    fun weightInRange(min: Double, max: Double): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("weight"), min, max)
        }
    }
    
    fun createdBetween(start: LocalDateTime, end: LocalDateTime): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("createdAt"), start, end)
        }
    }
    
    fun updatedBetween(start: LocalDateTime, end: LocalDateTime): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("updatedAt"), start, end)
        }
    }
}
```

---

## CONTINÚA EN EL PRÓXIMO DOCUMENTO...

Este archivo es demasiado extenso. He creado la estructura base.
Para completar el proyecto, necesitarás:

1. ✅ DTOs (Request/Response)
2. ✅ Controllers (REST endpoints)
3. ✅ Exception Handler
4. ✅ Configuration classes
5. ✅ Main Application
6. ✅ Frontend completo
7. ✅ Tests
8. ✅ Monitoring configs

Generaré un documento adicional con los archivos restantes.
