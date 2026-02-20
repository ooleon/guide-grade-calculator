package com.gradecalculator.infrastructure.web.dto

import jakarta.validation.constraints.*
import java.time.LocalDateTime

data class AverageResponse(
    val studentId: String,
    val simpleAverage: Double,
    val weightedAverage: Double,
    val totalGrades: Int,
    val letterGrade: String,
    val isPassing: Boolean
)