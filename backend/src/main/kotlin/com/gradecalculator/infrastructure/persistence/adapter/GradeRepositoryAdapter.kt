package com.gradecalculator.infrastructure.persistence.adapter

import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.GradeFilter
import com.gradecalculator.domain.model.Location
import com.gradecalculator.domain.port.out.GradeRepository
import com.gradecalculator.infrastructure.persistence.mapper.GradeEntityMapper
import com.gradecalculator.infrastructure.persistence.repository.JpaGradeRepository
import com.gradecalculator.infrastructure.persistence.specification.GradeSpecifications
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.PrecisionModel
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Component

@Component
class GradeRepositoryAdapter(
    private val jpaRepository: JpaGradeRepository,
    private val mapper: GradeEntityMapper
) : GradeRepository {

    private val geometryFactory = GeometryFactory(PrecisionModel(), 4326)

    override fun save(grade: Grade): Grade {
        val entity = mapper.toEntity(grade)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }

    override fun findById(id: String): Grade? {
        return jpaRepository.findById(id)
            .map { mapper.toDomain(it) }
            .orElse(null)
    }

    override fun findAll(): List<Grade> {
        return jpaRepository.findAll()
            .map { mapper.toDomain(it) }
    }

    override fun findByStudentId(studentId: String): List<Grade> {
        return jpaRepository.findByStudentId(studentId)
            .map { mapper.toDomain(it) }
    }

    override fun findByCategory(category: String): List<Grade> {
        return jpaRepository.findByCategory(category)
            .map { mapper.toDomain(it) }
    }

    override fun findByFilter(filter: GradeFilter): List<Grade> {
        var spec = Specification.where(GradeSpecifications.all())

        filter.studentId?.let {
            spec = spec.and(GradeSpecifications.hasStudentId(it))
        }

        filter.category?.let {
            spec = spec.and(GradeSpecifications.hasCategory(it))
        }

        if (filter.minScore != null && filter.maxScore != null) {
            spec = spec.and(GradeSpecifications.scoreInRange(filter.minScore, filter.maxScore))
        }

        if (filter.minWeight != null && filter.maxWeight != null) {
            spec = spec.and(GradeSpecifications.weightInRange(filter.minWeight, filter.maxWeight))
        }

        if (filter.startDate != null && filter.endDate != null) {
            spec = spec.and(GradeSpecifications.createdBetween(filter.startDate, filter.endDate))
        }

        return jpaRepository.findAll(spec)
            .map { mapper.toDomain(it) }
    }

    override fun findNearby(location: Location, radiusKm: Double): List<Grade> {
        val point = geometryFactory.createPoint(
            Coordinate(location.longitude, location.latitude)
        )
        val radiusMeters = radiusKm * 1000

        return jpaRepository.findNearbyLocation(point, radiusMeters)
            .map { mapper.toDomain(it) }
    }

    override fun deleteById(id: String) {
        jpaRepository.deleteById(id)
    }

    override fun existsById(id: String): Boolean {
        return jpaRepository.existsById(id)
    }

    override fun count(): Long {
        return jpaRepository.count()
    }

    override fun countByStudentId(studentId: String): Long {
        return jpaRepository.countByStudentId(studentId)
    }

    override fun countByCategory(category: String): Long {
        return jpaRepository.countByCategory(category)
    }
}