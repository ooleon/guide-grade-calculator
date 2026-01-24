package com.gradecalculator.domain.model

import java.time.LocalDateTime
import java.util.UUID

/**
 * Domain Entity - Grade
 * Representa una calificación en el dominio del negocio
 * No depende de ningún framework
 */
data class Grade(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val studentName: String,
    val subject: String,
    val score: Double,
    val weight: Double? = null,
    val category: String? = null,
    val location: Location? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    // Business Logic Methods
    
    fun isPassingGrade(): Boolean = score >= 60.0
    
    fun getWeightedScore(): Double {
        return if (weight == null || weight == 0.0) {
            score
        } else {
            score * (weight / 100.0)
        }
    }
    
    fun updateScore(newScore: Double): Grade {
        return this.copy(score = newScore, updatedAt = LocalDateTime.now())
    }
    
    fun updateWeight(newWeight: Double): Grade {
        return this.copy(weight = newWeight, updatedAt = LocalDateTime.now())
    }
    
    fun updateLocation(newLocation: Location): Grade {
        return this.copy(location = newLocation, updatedAt = LocalDateTime.now())
    }
    
    // Validation
    
    fun isValid(): Boolean {
        return studentId.isNotBlank() &&
                studentName.isNotBlank() &&
                subject.isNotBlank() &&
                score in 0.0..100.0 &&
                (weight == null || weight in 0.0..100.0) &&
                (location == null || location.isValid())
    }
    
    fun getLetterGrade(): String {
        return when {
            score >= 90 -> "A"
            score >= 80 -> "B"
            score >= 70 -> "C"
            score >= 60 -> "D"
            else -> "F"
        }
    }
    
    fun getGradeInfo(): String {
        return """
            Grade Information:
            - Student: $studentName ($studentId)
            - Subject: $subject
            - Score: $score (${getLetterGrade()})
            - Weight: ${weight?.let { "$it%" } ?: "N/A"}
            - Category: ${category ?: "N/A"}
            - Status: ${if (isPassingGrade()) "PASSING" else "FAILING"}
            - Location: ${location?.let { "(${it.latitude}, ${it.longitude})" } ?: "N/A"}
        """.trimIndent()
    }
}
