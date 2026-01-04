# TESTS DEL BACKEND - Kotlin

## GradeServiceTest.kt
**Path**: `backend/src/test/kotlin/com/gradecalculator/application/service/GradeServiceTest.kt`

```kotlin
package com.gradecalculator.application.service

import com.gradecalculator.domain.exception.GradeNotFoundException
import com.gradecalculator.domain.exception.InvalidGradeException
import com.gradecalculator.domain.model.Grade
import com.gradecalculator.domain.model.Location
import com.gradecalculator.domain.port.out.GradeRepository
import io.mockk.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime

class GradeServiceTest {
    
    private lateinit var gradeRepository: GradeRepository
    private lateinit var gradeService: GradeService
    
    @BeforeEach
    fun setUp() {
        gradeRepository = mockk()
        gradeService = GradeService(gradeRepository)
    }
    
    @AfterEach
    fun tearDown() {
        clearAllMocks()
    }
    
    @Test
    fun `createGrade should save valid grade`() {
        // Given
        val grade = Grade(
            studentId = "S001",
            studentName = "John Doe",
            subject = "Math",
            score = 85.0,
            weight = 50.0,
            category = "Exam",
            location = Location(-25.4284, -49.2733)
        )
        
        every { gradeRepository.save(any()) } returns grade
        
        // When
        val result = gradeService.createGrade(grade)
        
        // Then
        assertNotNull(result)
        assertEquals("S001", result.studentId)
        verify(exactly = 1) { gradeRepository.save(any()) }
    }
    
    @Test
    fun `createGrade should throw exception for invalid grade`() {
        // Given
        val invalidGrade = Grade(
            studentId = "",
            studentName = "John Doe",
            subject = "Math",
            score = 85.0
        )
        
        // When & Then
        assertThrows<InvalidGradeException> {
            gradeService.createGrade(invalidGrade)
        }
        
        verify(exactly = 0) { gradeRepository.save(any()) }
    }
    
    @Test
    fun `createGrade should reject score outside valid range`() {
        // Given
        val invalidScoreGrade = Grade(
            studentId = "S001",
            studentName = "John Doe",
            subject = "Math",
            score = 150.0  // Invalid score
        )
        
        // When & Then
        assertThrows<InvalidGradeException> {
            gradeService.createGrade(invalidScoreGrade)
        }
    }
    
    @Test
    fun `updateGrade should update existing grade`() {
        // Given
        val id = "123"
        val grade = Grade(
            id = id,
            studentId = "S001",
            studentName = "John Doe",
            subject = "Math",
            score = 90.0
        )
        
        every { gradeRepository.existsById(id) } returns true
        every { gradeRepository.save(any()) } returns grade
        
        // When
        val result = gradeService.updateGrade(id, grade)
        
        // Then
        assertEquals(90.0, result.score)
        verify { gradeRepository.existsById(id) }
        verify { gradeRepository.save(any()) }
    }
    
    @Test
    fun `updateGrade should throw exception for non-existent grade`() {
        // Given
        val id = "999"
        val grade = Grade(
            studentId = "S001",
            studentName = "John Doe",
            subject = "Math",
            score = 85.0
        )
        
        every { gradeRepository.existsById(id) } returns false
        
        // When & Then
        assertThrows<GradeNotFoundException> {
            gradeService.updateGrade(id, grade)
        }
        
        verify { gradeRepository.existsById(id) }
        verify(exactly = 0) { gradeRepository.save(any()) }
    }
    
    @Test
    fun `deleteGrade should delete existing grade`() {
        // Given
        val id = "123"
        
        every { gradeRepository.existsById(id) } returns true
        every { gradeRepository.deleteById(id) } just Runs
        
        // When
        gradeService.deleteGrade(id)
        
        // Then
        verify { gradeRepository.existsById(id) }
        verify { gradeRepository.deleteById(id) }
    }
    
    @Test
    fun `calculateStudentAverage should return correct average`() {
        // Given
        val studentId = "S001"
        val grades = listOf(
            Grade(studentId = studentId, studentName = "John", subject = "Math", score = 80.0),
            Grade(studentId = studentId, studentName = "John", subject = "Science", score = 90.0),
            Grade(studentId = studentId, studentName = "John", subject = "History", score = 70.0)
        )
        
        every { gradeRepository.findByStudentId(studentId) } returns grades
        
        // When
        val average = gradeService.calculateStudentAverage(studentId)
        
        // Then
        assertEquals(80.0, average, 0.01)
    }
    
    @Test
    fun `calculateStudentAverage should return 0 for no grades`() {
        // Given
        val studentId = "S999"
        
        every { gradeRepository.findByStudentId(studentId) } returns emptyList()
        
        // When
        val average = gradeService.calculateStudentAverage(studentId)
        
        // Then
        assertEquals(0.0, average)
    }
    
    @Test
    fun `calculateWeightedAverage should return correct weighted average`() {
        // Given
        val studentId = "S001"
        val grades = listOf(
            Grade(studentId = studentId, studentName = "John", subject = "Math", score = 80.0, weight = 50.0),
            Grade(studentId = studentId, studentName = "John", subject = "Science", score = 90.0, weight = 50.0)
        )
        
        every { gradeRepository.findByStudentId(studentId) } returns grades
        
        // When
        val average = gradeService.calculateWeightedAverage(studentId)
        
        // Then
        assertEquals(85.0, average, 0.01)
    }
}
```

## LocationTest.kt
**Path**: `backend/src/test/kotlin/com/gradecalculator/domain/model/LocationTest.kt`

```kotlin
package com.gradecalculator.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class LocationTest {
    
    @Test
    fun `should create valid location`() {
        // Given & When
        val location = Location(latitude = -25.4284, longitude = -49.2733)
        
        // Then
        assertEquals(-25.4284, location.latitude)
        assertEquals(-49.2733, location.longitude)
        assertTrue(location.isValid())
    }
    
    @Test
    fun `should reject invalid latitude`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            Location(latitude = 100.0, longitude = -49.2733)
        }
        
        assertThrows<IllegalArgumentException> {
            Location(latitude = -100.0, longitude = -49.2733)
        }
    }
    
    @Test
    fun `should reject invalid longitude`() {
        // When & Then
        assertThrows<IllegalArgumentException> {
            Location(latitude = -25.4284, longitude = 200.0)
        }
        
        assertThrows<IllegalArgumentException> {
            Location(latitude = -25.4284, longitude = -200.0)
        }
    }
    
    @Test
    fun `should calculate distance correctly`() {
        // Given
        val location1 = Location(latitude = -25.4284, longitude = -49.2733)
        val location2 = Location(latitude = -25.5000, longitude = -49.3000)
        
        // When
        val distance = location1.distanceToKm(location2)
        
        // Then
        assertTrue(distance > 0)
        assertTrue(distance < 20) // Should be less than 20km
    }
    
    @Test
    fun `should verify if within radius`() {
        // Given
        val location1 = Location(latitude = -25.4284, longitude = -49.2733)
        val location2 = Location(latitude = -25.5000, longitude = -49.3000)
        
        // When
        val isWithin = location1.isWithinRadiusKm(location2, 20.0)
        
        // Then
        assertTrue(isWithin)
    }
    
    @Test
    fun `should convert to WKT format`() {
        // Given
        val location = Location(latitude = -25.4284, longitude = -49.2733)
        
        // When
        val wkt = location.toWkt()
        
        // Then
        assertEquals("POINT(-49.2733 -25.4284)", wkt)
    }
    
    @Test
    fun `should parse from WKT format`() {
        // Given
        val wkt = "POINT(-49.2733 -25.4284)"
        
        // When
        val location = Location.fromWkt(wkt)
        
        // Then
        assertNotNull(location)
        assertEquals(-25.4284, location!!.latitude, 0.0001)
        assertEquals(-49.2733, location.longitude, 0.0001)
    }
}
```

## GradeControllerIntegrationTest.kt
**Path**: `backend/src/integrationTest/kotlin/com/gradecalculator/infrastructure/web/controller/GradeControllerIntegrationTest.kt`

```kotlin
package com.gradecalculator.infrastructure.web.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.gradecalculator.infrastructure.web.dto.GradeRequest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class GradeControllerIntegrationTest {
    
    @Autowired
    private lateinit var mockMvc: MockMvc
    
    @Autowired
    private lateinit var objectMapper: ObjectMapper
    
    companion object {
        @Container
        val postgres = PostgreSQLContainer<Nothing>("postgis/postgis:15-3.4").apply {
            withDatabaseName("testdb")
            withUsername("test")
            withPassword("test")
        }
        
        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
        }
    }
    
    @Test
    fun `should create grade successfully`() {
        // Given
        val request = GradeRequest(
            studentId = "S001",
            studentName = "John Doe",
            subject = "Math",
            score = 85.0,
            weight = 50.0,
            category = "Exam",
            latitude = -25.4284,
            longitude = -49.2733
        )
        
        // When & Then
        mockMvc.perform(
            post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.studentId").value("S001"))
            .andExpect(jsonPath("$.score").value(85.0))
            .andExpect(jsonPath("$.isPassing").value(true))
    }
    
    @Test
    fun `should reject invalid score`() {
        // Given
        val request = GradeRequest(
            studentId = "S001",
            studentName = "John Doe",
            subject = "Math",
            score = 150.0, // Invalid
            weight = 50.0
        )
        
        // When & Then
        mockMvc.perform(
            post("/api/grades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
    }
    
    @Test
    fun `should get all grades`() {
        // When & Then
        mockMvc.perform(get("/api/grades"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
    }
    
    @Test
    fun `should get system info with Java version`() {
        // When & Then
        mockMvc.perform(get("/api/system/info"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.javaVersion").exists())
            .andExpect(jsonPath("$.kotlinVersion").exists())
    }
}
```

## DateFilterTest.kt
**Path**: `backend/src/test/kotlin/com/gradecalculator/domain/model/DateFilterTest.kt`

```kotlin
package com.gradecalculator.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class DateFilterTest {
    
    @Test
    fun `should accept valid date range`() {
        // Given
        val start = LocalDateTime.of(2024, 1, 1, 0, 0)
        val end = LocalDateTime.of(2024, 12, 31, 23, 59)
        
        val filter = GradeFilter(
            startDate = start,
            endDate = end
        )
        
        // Then
        assertTrue(filter.isValid())
    }
    
    @Test
    fun `should reject invalid date range`() {
        // Given
        val start = LocalDateTime.of(2024, 12, 31, 23, 59)
        val end = LocalDateTime.of(2024, 1, 1, 0, 0)
        
        val filter = GradeFilter(
            startDate = start,
            endDate = end
        )
        
        // Then
        assertFalse(filter.isValid())
    }
    
    @Test
    fun `should parse date strings correctly`() {
        // Given
        val dateString = "2024-01-15T10:30:00"
        
        // When
        val dateTime = LocalDateTime.parse(dateString)
        
        // Then
        assertEquals(2024, dateTime.year)
        assertEquals(1, dateTime.monthValue)
        assertEquals(15, dateTime.dayOfMonth)
    }
    
    @Test
    fun `should reject malformed date strings`() {
        // Given
        val malformedDate = "2024-13-45"  // Invalid month/day
        
        // When & Then
        assertThrows(Exception::class.java) {
            LocalDateTime.parse(malformedDate)
        }
    }
}
```

Ver archivo BACKEND_TESTS_PART2.md para más tests...
