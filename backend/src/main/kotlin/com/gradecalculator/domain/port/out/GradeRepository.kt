package com.gradecalculator.domain.port.out

import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.GradeFilter
import com.gradecalculator.domain.model.Location

/**
 * Output Port - Repository Interface
 * Define el contrato para persistencia sin implementación
 * Hexagonal Architecture - Puerto de Salida
 */
interface GradeRepository {
    
    fun save(grade: Grade): Grade
    
    fun findById(id: String): Grade?
    
    fun findAll(): List<Grade>
    
    fun findByStudentId(studentId: String): List<Grade>
    
    fun findByCategory(category: String): List<Grade>
    
    fun findByFilter(filter: GradeFilter): List<Grade>
    
    fun findNearby(location: Location, radiusKm: Double): List<Grade>
    
    fun deleteById(id: String)
    
    fun existsById(id: String): Boolean
    
    fun count(): Long
    
    fun countByStudentId(studentId: String): Long
    
    fun countByCategory(category: String): Long
}
