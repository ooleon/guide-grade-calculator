package com.gradecalculator.infrastructure.persistence.entity

import jakarta.persistence.*
import org.locationtech.jts.geom.Point
import java.time.LocalDateTime

/**
 * JPA Entity - Grade Entity
 * Adaptador de infraestructura para persistencia
 * Mapea el modelo de dominio a la base de datos con PostGIS
 */
@Entity
@Table(
    name = "grades",
    indexes = [
        Index(name = "idx_student_id", columnList = "student_id"),
        Index(name = "idx_category", columnList = "category"),
        Index(name = "idx_score", columnList = "score"),
        Index(name = "idx_weight", columnList = "weight"),
        Index(name = "idx_created_at", columnList = "created_at"),
        Index(name = "idx_updated_at", columnList = "updated_at")
    ]
)
data class GradeEntity(
    
    @Id
    @Column(nullable = false, length = 255)
    var id: String,
    
    @Column(name = "student_id", nullable = false, length = 255)
    var studentId: String,
    
    @Column(name = "student_name", nullable = false, length = 255)
    var studentName: String,
    
    @Column(nullable = false, length = 255)
    var subject: String,
    
    @Column(nullable = false)
    var score: Double,
    
    @Column
    var weight: Double? = null,
    
    @Column(length = 100)
    var category: String? = null,
    
    // PostGIS Point geometry
    @Column(columnDefinition = "geography(Point,4326)")
    var location: Point? = null,
    
    // Almacenar también lat/lon para facilitar queries
    @Column
    var latitude: Double? = null,
    
    @Column
    var longitude: Double? = null,
    
    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime,
    
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime
) {
    @PrePersist
    protected fun onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now()
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now()
        }
    }
    
    @PreUpdate
    protected fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
}
