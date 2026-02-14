package com.gradecalculator.infrastructure.persistence.specification

import com.gradecalculator.infrastructure.persistence.entity.GradeEntity
import org.springframework.data.jpa.domain.Specification
import java.time.LocalDateTime

object GradeSpecifications {

    fun all(): Specification<GradeEntity> {
        return Specification { root, _, _ ->
            null
        }
    }

    fun hasStudentId(studentId: String): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.equal(root.get<String>("studentId"), studentId)
        }
    }

    fun hasCategory(category: String): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.equal(root.get<String>("category"), category)
        }
    }

    fun scoreInRange(min: Double, max: Double): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("score"), min, max)
        }
    }

    fun weightInRange(min: Double, max: Double): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("weight"), min, max)
        }
    }

    fun createdBetween(start: LocalDateTime, end: LocalDateTime): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("createdAt"), start, end)
        }
    }

    fun updatedBetween(start: LocalDateTime, end: LocalDateTime): Specification<GradeEntity> {
        return Specification { root, _, cb ->
            cb.between(root.get("updatedAt"), start, end)
        }
    }
}