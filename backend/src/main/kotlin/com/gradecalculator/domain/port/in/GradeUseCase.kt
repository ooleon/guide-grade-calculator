package com.gradecalculator.domain.port.`in`

import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.GradeFilter
import com.gradecalculator.domain.model.Location

/**
 * Input Port - Use Case Interface
 * Define las operaciones que la aplicación puede realizar
 * Hexagonal Architecture - Puerto de Entrada
 */
interface GradeUseCase {
    
    // CRUD Operations
    fun createGrade(grade: Grade): Grade
    
    fun updateGrade(id: String, grade: Grade): Grade
    
    fun deleteGrade(id: String)
    
    fun getGradeById(id: String): Grade
    
    fun getAllGrades(): List<Grade>
    
    // Query Operations
    fun getGradesByStudentId(studentId: String): List<Grade>
    
    fun getGradesByCategory(category: String): List<Grade>
    
    fun filterGrades(filter: GradeFilter): List<Grade>
    
    fun findGradesNearby(location: Location, radiusKm: Double): List<Grade>
    
    // Calculation Operations
    fun calculateStudentAverage(studentId: String): Double
    
    fun calculateWeightedAverage(studentId: String): Double
    
    fun calculateCategoryAverage(category: String): Double
    
    // Statistics
    fun getStudentStatistics(studentId: String): StudentStatistics
    
    fun getCategoryStatistics(category: String): CategoryStatistics
}

/**
 * Statistics Data Classes
 */
data class StudentStatistics(
    val studentId: String,
    val studentName: String,
    val totalGrades: Int,
    val simpleAverage: Double,
    val weightedAverage: Double,
    val highestScore: Double,
    val lowestScore: Double,
    val letterGrade: String,
    val isPassing: Boolean,
    val gradesByCategory: Map<String, Int>
)

data class CategoryStatistics(
    val category: String,
    val totalGrades: Int,
    val averageScore: Double,
    val highestScore: Double,
    val lowestScore: Double,
    val passingRate: Double
)
