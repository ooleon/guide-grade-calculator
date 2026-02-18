package com.gradecalculator.infrastructure.web.dto

import jakarta.validation.constraints.*
import java.time.LocalDateTime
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