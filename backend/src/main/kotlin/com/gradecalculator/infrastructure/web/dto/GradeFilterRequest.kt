package com.gradecalculator.infrastructure.web.dto

import jakarta.validation.constraints.*
import java.time.LocalDateTime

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