package com.gradecalculator.domain.model

import java.time.LocalDateTime

/**
 * Value Object - Grade Filter
 * Representa los criterios de filtrado para calificaciones
 */
data class GradeFilter(
    val studentId: String? = null,
    val category: String? = null,
    val minScore: Double? = null,
    val maxScore: Double? = null,
    val minWeight: Double? = null,
    val maxWeight: Double? = null,
    val startDate: LocalDateTime? = null,
    val endDate: LocalDateTime? = null,
    val location: Location? = null,
    val radiusKm: Double? = null
) {
    fun hasFilters(): Boolean {
        return studentId != null ||
                category != null ||
                minScore != null ||
                maxScore != null ||
                minWeight != null ||
                maxWeight != null ||
                startDate != null ||
                endDate != null ||
                (location != null && radiusKm != null)
    }
    
    fun isValid(): Boolean {
        // Validar rangos de score
        if (minScore != null && maxScore != null && minScore > maxScore) {
            return false
        }
        
        // Validar rangos de weight
        if (minWeight != null && maxWeight != null && minWeight > maxWeight) {
            return false
        }
        
        // Validar rangos de fechas
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            return false
        }
        
        // Validar score en rango válido
        if (minScore != null && minScore !in 0.0..100.0) return false
        if (maxScore != null && maxScore !in 0.0..100.0) return false
        
        // Validar weight en rango válido
        if (minWeight != null && minWeight !in 0.0..100.0) return false
        if (maxWeight != null && maxWeight !in 0.0..100.0) return false
        
        // Validar radio
        if (radiusKm != null && radiusKm <= 0) return false
        
        return true
    }
    
    override fun toString(): String {
        val filters = mutableListOf<String>()
        
        studentId?.let { filters.add("studentId=$it") }
        category?.let { filters.add("category=$it") }
        minScore?.let { filters.add("minScore=$it") }
        maxScore?.let { filters.add("maxScore=$it") }
        minWeight?.let { filters.add("minWeight=$it") }
        maxWeight?.let { filters.add("maxWeight=$it") }
        startDate?.let { filters.add("startDate=$it") }
        endDate?.let { filters.add("endDate=$it") }
        location?.let { filters.add("location=$it") }
        radiusKm?.let { filters.add("radiusKm=$it") }
        
        return "GradeFilter(${filters.joinToString(", ")})"
    }
}
