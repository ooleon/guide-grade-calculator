package com.gradecalculator.infrastructure.web.controller

import com.gradecalculator.domain.model.*
import com.gradecalculator.domain.port.`in`.GradeUseCase
import com.gradecalculator.infrastructure.web.dto.*
//import com.gradecalculator.infrastructure.web.mapper.GradeDtoMapper
import com.gradecalculator.infrastructure.persistence.mapper.GradeEntityMapper

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime




@RestController
@RequestMapping("/api/grades")
@CrossOrigin(origins = ["\${cors.allowed-origins}"])
@Tag(name = "Grades", description = "Grade management API")
class GradeController(
    private val gradeUseCase: GradeUseCase,
    private val mapper: GradeEntityMapper
) {
    private val logger = LogManager.getLogger(GradeController::class.java)

    @PostMapping
    @Operation(summary = "Create a new grade")
    fun createGrade(@Valid @RequestBody request: GradeRequest): ResponseEntity<GradeResponse> {
        logger.info("Creating grade for student: ${request.studentId}")
        val grade = mapper.toDomain(request)
        val created = gradeUseCase.createGrade(grade)
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created))
    }

    @GetMapping
    @Operation(summary = "Get all grades")
    fun getAllGrades(): ResponseEntity<List<GradeResponse>> {
        val grades = gradeUseCase.getAllGrades() .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get grade by ID")
    fun getGradeById(@PathVariable id: String): ResponseEntity<GradeResponse> {
        val grade = gradeUseCase.getGradeById(id)
        return ResponseEntity.ok(mapper.toResponse(grade))
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update grade")
    fun updateGrade(
        @PathVariable id: String,
        @Valid @RequestBody request: GradeRequest
    ): ResponseEntity<GradeResponse> {
        val grade = mapper.toDomain(request)
        val updated = gradeUseCase.updateGrade(id, grade)
        return ResponseEntity.ok(mapper.toResponse(updated))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete grade")
    fun deleteGrade(@PathVariable id: String): ResponseEntity<Void> {
        gradeUseCase.deleteGrade(id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get grades by student")
    fun getGradesByStudent(@PathVariable studentId: String): ResponseEntity<List<GradeResponse>> {
        val grades = gradeUseCase.getGradesByStudentId(studentId)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get grades by category")
    fun getGradesByCategory(@PathVariable category: String): ResponseEntity<List<GradeResponse>> {
        val grades = gradeUseCase.getGradesByCategory(category)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }

    @PostMapping("/filter")
    @Operation(summary = "Filter grades")
    fun filterGrades(@RequestBody filterRequest: GradeFilterRequest): ResponseEntity<List<GradeResponse>> {
        val filter:GradeFilter = mapper.toFilter(filterRequest)
        val grades = gradeUseCase.filterGrades(filter)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find grades nearby a location")
    fun findNearby(
        @RequestParam lat: Double,
        @RequestParam lon: Double,
        @RequestParam(defaultValue = "10.0") radiusKm: Double
    ): ResponseEntity<List<GradeResponse>> {
        val location = Location(lat, lon)
        val grades = gradeUseCase.findGradesNearby(location, radiusKm)
            .map { mapper.toResponse(it) }
        return ResponseEntity.ok(grades)
    }

    @GetMapping("/calculate/{studentId}")
    @Operation(summary = "Calculate student average")
    fun calculateAverage(@PathVariable studentId: String): ResponseEntity<AverageResponse> {
        val simple = gradeUseCase.calculateStudentAverage(studentId)
        val weighted = gradeUseCase.calculateWeightedAverage(studentId)
        val grades = gradeUseCase.getGradesByStudentId(studentId)

        val response = AverageResponse(
            studentId = studentId,
            simpleAverage = simple,
            weightedAverage = weighted,
            totalGrades = grades.size,
            letterGrade = getLetterGrade(weighted),
            isPassing = weighted >= 60.0
        )

        return ResponseEntity.ok(response)
    }

    private fun getLetterGrade(score: Double): String = when {
        score >= 90 -> "A"
        score >= 80 -> "B"
        score >= 70 -> "C"
        score >= 60 -> "D"
        else -> "F"
    }
}

