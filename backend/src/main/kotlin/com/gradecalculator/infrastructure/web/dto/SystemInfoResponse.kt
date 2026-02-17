package com.gradecalculator.infrastructure.web.dto

import jakarta.validation.constraints.*
import java.time.LocalDateTime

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