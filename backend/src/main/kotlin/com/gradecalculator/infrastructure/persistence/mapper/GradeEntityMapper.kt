package com.gradecalculator.infrastructure.persistence.mapper

import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.GradeFilter
import com.gradecalculator.domain.model.Location
import com.gradecalculator.infrastructure.persistence.entity.GradeEntity
import com.gradecalculator.infrastructure.web.dto.GradeFilterRequest
import com.gradecalculator.infrastructure.web.dto.GradeRequest
import com.gradecalculator.infrastructure.web.dto.GradeResponse
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Point
import org.locationtech.jts.geom.PrecisionModel
import org.springframework.stereotype.Component

@Component
class GradeEntityMapper {

    private val geometryFactory = GeometryFactory(PrecisionModel(), 4326)

    fun toEntity(grade: Grade): GradeEntity {
        val point = grade.location?.let { createPoint(it) }

        return GradeEntity(
            id = grade.id,
            studentId = grade.studentId,
            studentName = grade.studentName,
            subject = grade.subject,
            score = grade.score,
            weight = grade.weight,
            category = grade.category,
            location = point,
            latitude = grade.location?.latitude,
            longitude = grade.location?.longitude,
            createdAt = grade.createdAt,
            updatedAt = grade.updatedAt
        )
    }

    fun toDomain(gradeRequest: GradeRequest): Grade {


        return Grade(
            id = gradeRequest.studentId,
            studentId = gradeRequest.studentId,
            studentName = gradeRequest.studentName,
            subject = gradeRequest.subject,
            score = gradeRequest.score,
            weight = gradeRequest.weight,
            category = gradeRequest.category,
            location = createLocation(gradeRequest.latitude, gradeRequest.longitude)
        )
    }

    fun toDomain(entity: GradeEntity): Grade {
        val location = entity.location?.let {
            Location(
                latitude = it.y,
                longitude = it.x
            )
        }

        return Grade(
            id = entity.id,
            studentId = entity.studentId,
            studentName = entity.studentName,
            subject = entity.subject,
            score = entity.score,
            weight = entity.weight,
            category = entity.category,
            location = location,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    private fun createPoint(location: Location): Point {
        return geometryFactory.createPoint(
            Coordinate(location.longitude, location.latitude)
        )
    }

    private fun createLocation(latitude:Double?, longitude:Double?): Location? {
        val location: Location? = (latitude != null && longitude != null)?.let {
            Location(
                latitude ?: 0.0,
                longitude ?: 0.0
            )
        }
        return location
    }


    fun toResponse(grade: Grade): GradeResponse {

//        val point = grade.location?.let { createPoint(it) }

        return GradeResponse(
            id = grade.id,
            studentId = grade.studentId,
            studentName = grade.studentName,
            subject = grade.subject,
            score = grade.score,
            weight = grade.weight,
            category = grade.category,
//            location = point,
            latitude = grade.location?.latitude,
            longitude = grade.location?.longitude,
            createdAt = grade.createdAt,
            updatedAt = grade.updatedAt,
            false,
            0.0,
            ""
        )
    }

    fun toFilter(filterRequest: GradeFilterRequest): GradeFilter {

        return GradeFilter(
            studentId = filterRequest.studentId,
            category = filterRequest.category,
            minScore = filterRequest.minScore,
            maxScore = filterRequest.maxScore,
            minWeight = filterRequest.minWeight,
            maxWeight = filterRequest.maxWeight,
            startDate = filterRequest.startDate,
            endDate = filterRequest.endDate,
            location = createLocation(filterRequest.latitude, filterRequest.longitude),
            radiusKm = filterRequest.radiusKm
        )
    }


}