package com.gradecalculator.infrastructure.web.controller

import com.gradecalculator.infrastructure.web.dto.SystemInfoResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.boot.info.BuildProperties
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.lang.management.ManagementFactory
import java.time.LocalDateTime



@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = ["\${cors.allowed-origins}"])
@Tag(name = "System", description = "System information API")
class SystemController(
    private val buildProperties: BuildProperties?
) {

    @GetMapping("/info")
    @Operation(summary = "Get system information")
    fun getSystemInfo(): ResponseEntity<SystemInfoResponse> {
        val runtime = Runtime.getRuntime()
        val uptime = ManagementFactory.getRuntimeMXBean().uptime

        val info = SystemInfoResponse(
            applicationName = buildProperties?.name ?: "grade-calculator-kotlin",
            version = buildProperties?.version ?: "1.0.0",
            javaVersion = System.getProperty("java.version"),
            javaVendor = System.getProperty("java.vendor"),
            kotlinVersion = KotlinVersion.CURRENT.toString(),
            springBootVersion = buildProperties?.get("spring-boot.version") ?: "3.2.0",
            environment = System.getProperty("spring.profiles.active") ?: "development",
            uptime = uptime,
            timestamp = LocalDateTime.now()
        )

        return ResponseEntity.ok(info)
    }

    @GetMapping("/health")
    @Operation(summary = "Health check")
    fun healthCheck(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "UP",
            "timestamp" to LocalDateTime.now().toString()
        ))
    }
}