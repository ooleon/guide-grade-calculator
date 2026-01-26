package com.gradecalculator.application.service

import com.gradecalculator.domain.exception.GradeNotFoundException
import com.gradecalculator.domain.exception.InvalidFilterException
import com.gradecalculator.domain.exception.InvalidGradeException
import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.GradeFilter
import com.gradecalculator.domain.model.Location
import com.gradecalculator.domain.port.`in`.CategoryStatistics
import com.gradecalculator.domain.port.`in`.GradeUseCase
import com.gradecalculator.domain.port.`in`.StudentStatistics
import com.gradecalculator.domain.port.out.GradeRepository
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.springframework.stereotype.Service

/**
 * Application Service - Grade Service
 * Implementa los casos de uso definidos en el puerto de entrada
 * Coordina la lógica de aplicación
 */
@Service
class GradeService(
    private val gradeRepository: GradeRepository
) : GradeUseCase {
    
    private val logger: Logger = LogManager.getLogger(GradeService::class.java)
    
    override fun createGrade(grade: Grade): Grade {
        logger.info("Creating grade for student: ${grade.studentId}")
        
        validateGrade(grade)
        
        val savedGrade = gradeRepository.save(grade)
        
        logger.info("Grade created successfully with id: ${savedGrade.id}")
        return savedGrade
    }
    
    override fun updateGrade(id: String, grade: Grade): Grade {
        logger.info("Updating grade with id: $id")
        
        if (!gradeRepository.existsById(id)) {
            logger.error("Grade not found with id: $id")
            throw GradeNotFoundException(id)
        }
        
        validateGrade(grade)
        
        val updatedGrade = grade.copy(id = id)
        val saved = gradeRepository.save(updatedGrade)
        
        logger.info("Grade updated successfully: $id")
        return saved
    }
    
    override fun deleteGrade(id: String) {
        logger.info("Deleting grade with id: $id")
        
        if (!gradeRepository.existsById(id)) {
            logger.error("Grade not found with id: $id")
            throw GradeNotFoundException(id)
        }
        
        gradeRepository.deleteById(id)
        logger.info("Grade deleted successfully: $id")
    }
    
    override fun getGradeById(id: String): Grade {
        logger.debug("Fetching grade by id: $id")
        
        return gradeRepository.findById(id)
            ?: throw GradeNotFoundException(id)
    }
    
    override fun getAllGrades(): List<Grade> {
        logger.debug("Fetching all grades")
        return gradeRepository.findAll()
    }
    
    override fun getGradesByStudentId(studentId: String): List<Grade> {
        logger.debug("Fetching grades for student: $studentId")
        return gradeRepository.findByStudentId(studentId)
    }
    
    override fun getGradesByCategory(category: String): List<Grade> {
        logger.debug("Fetching grades for category: $category")
        return gradeRepository.findByCategory(category)
    }
    
    override fun filterGrades(filter: GradeFilter): List<Grade> {
        logger.info("Filtering grades with: $filter")
        
        if (!filter.isValid()) {
            logger.error("Invalid filter: $filter")
            throw InvalidFilterException("Invalid filter parameters")
        }
        
        val results = gradeRepository.findByFilter(filter)
        logger.debug("Filter returned ${results.size} results")
        
        return results
    }
    
    override fun findGradesNearby(location: Location, radiusKm: Double): List<Grade> {
        logger.info("Finding grades near location: $location within $radiusKm km")
        
        require(radiusKm > 0) { "Radius must be positive" }
        
        val results = gradeRepository.findNearby(location, radiusKm)
        logger.debug("Found ${results.size} grades nearby")
        
        return results
    }
    
    override fun calculateStudentAverage(studentId: String): Double {
        logger.debug("Calculating simple average for student: $studentId")
        
        val grades = gradeRepository.findByStudentId(studentId)
        
        if (grades.isEmpty()) {
            logger.warn("No grades found for student: $studentId")
            return 0.0
        }
        
        val average = grades.map { it.score }.average()
        logger.debug("Simple average for $studentId: $average")
        
        return average
    }
    
    override fun calculateWeightedAverage(studentId: String): Double {
        logger.debug("Calculating weighted average for student: $studentId")
        
        val grades = gradeRepository.findByStudentId(studentId)
        
        if (grades.isEmpty()) {
            logger.warn("No grades found for student: $studentId")
            return 0.0
        }
        
        // Check if all grades have weights
        val allHaveWeights = grades.all { it.weight != null && it.weight > 0 }
        
        if (!allHaveWeights) {
            logger.debug("Not all grades have weights, returning simple average")
            return calculateStudentAverage(studentId)
        }
        
        val totalWeightedScore = grades.sumOf { it.getWeightedScore() }
        val totalWeight = grades.sumOf { it.weight ?: 0.0 }
        
        if (totalWeight == 0.0) {
            return 0.0
        }
        
        val weightedAverage = (totalWeightedScore / totalWeight) * 100
        logger.debug("Weighted average for $studentId: $weightedAverage")
        
        return weightedAverage
    }
    
    override fun calculateCategoryAverage(category: String): Double {
        logger.debug("Calculating average for category: $category")
        
        val grades = gradeRepository.findByCategory(category)
        
        if (grades.isEmpty()) {
            logger.warn("No grades found for category: $category")
            return 0.0
        }
        
        return grades.map { it.score }.average()
    }
    
    override fun getStudentStatistics(studentId: String): StudentStatistics {
        logger.info("Calculating statistics for student: $studentId")
        
        val grades = gradeRepository.findByStudentId(studentId)
        
        if (grades.isEmpty()) {
            logger.warn("No grades found for student: $studentId")
            throw GradeNotFoundException("No grades found for student: $studentId")
        }
        
        val simpleAverage = grades.map { it.score }.average()
        val weightedAverage = calculateWeightedAverage(studentId)
        
        val statistics = StudentStatistics(
            studentId = studentId,
            studentName = grades.first().studentName,
            totalGrades = grades.size,
            simpleAverage = simpleAverage,
            weightedAverage = weightedAverage,
            highestScore = grades.maxOf { it.score },
            lowestScore = grades.minOf { it.score },
            letterGrade = getLetterGrade(weightedAverage),
            isPassing = weightedAverage >= 60.0,
            gradesByCategory = grades.groupBy { it.category ?: "N/A" }
                .mapValues { it.value.size }
        )
        
        logger.debug("Statistics calculated for $studentId")
        return statistics
    }
    
    override fun getCategoryStatistics(category: String): CategoryStatistics {
        logger.info("Calculating statistics for category: $category")
        
        val grades = gradeRepository.findByCategory(category)
        
        if (grades.isEmpty()) {
            logger.warn("No grades found for category: $category")
            throw GradeNotFoundException("No grades found for category: $category")
        }
        
        val scores = grades.map { it.score }
        val passingGrades = grades.count { it.isPassingGrade() }
        
        val statistics = CategoryStatistics(
            category = category,
            totalGrades = grades.size,
            averageScore = scores.average(),
            highestScore = scores.max(),
            lowestScore = scores.min(),
            passingRate = (passingGrades.toDouble() / grades.size) * 100
        )
        
        logger.debug("Statistics calculated for category: $category")
        return statistics
    }
    
    // Private helper methods
    
    private fun validateGrade(grade: Grade) {
        if (!grade.isValid()) {
            logger.error("Invalid grade: $grade")
            throw InvalidGradeException("Grade validation failed: $grade")
        }
    }
    
    private fun getLetterGrade(score: Double): String {
        return when {
            score >= 90 -> "A"
            score >= 80 -> "B"
            score >= 70 -> "C"
            score >= 60 -> "D"
            else -> "F"
        }
    }
}
