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