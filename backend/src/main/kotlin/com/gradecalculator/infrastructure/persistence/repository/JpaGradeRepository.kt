package com.gradecalculator.infrastructure.persistence.repository

import com.gradecalculator.infrastructure.persistence.entity.GradeEntity
import org.locationtech.jts.geom.Point
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

/**
 * Spring Data JPA Repository con soporte PostGIS
 */
@Repository
interface JpaGradeRepository : JpaRepository<GradeEntity, String>, JpaSpecificationExecutor<GradeEntity> {
    
    fun findByStudentId(studentId: String): List<GradeEntity>
    
    fun findByCategory(category: String): List<GradeEntity>
    
    fun findByScoreBetween(minScore: Double, maxScore: Double): List<GradeEntity>
    
    fun findByWeightBetween(minWeight: Double, maxWeight: Double): List<GradeEntity>
    
    fun findByCreatedAtBetween(start: LocalDateTime, end: LocalDateTime): List<GradeEntity>
    
    fun findByUpdatedAtBetween(start: LocalDateTime, end: LocalDateTime): List<GradeEntity>
    
    fun countByStudentId(studentId: String): Long
    
    fun countByCategory(category: String): Long
    
    /**
     * Encuentra calificaciones dentro de un radio (en metros) de una ubicación
     * Usa funciones PostGIS para cálculo geográfico eficiente
     */
    @Query("""
        SELECT g FROM GradeEntity g 
        WHERE g.location IS NOT NULL 
        AND function('ST_DWithin', g.location, :point, :radiusMeters) = true
    """)
    fun findNearbyLocation(
        @Param("point") point: Point,
        @Param("radiusMeters") radiusMeters: Double
    ): List<GradeEntity>
    
    /**
     * Calcula la distancia en metros de todas las calificaciones a un punto
     */
    @Query("""
        SELECT g, function('ST_Distance', g.location, :point) as distance 
        FROM GradeEntity g 
        WHERE g.location IS NOT NULL 
        ORDER BY distance ASC
    """)
    fun findAllWithDistance(@Param("point") point: Point): List<Array<Any>>
}
