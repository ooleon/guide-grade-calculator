package com.gradecalculator.domain.exception

/**
 * Domain Exception - Grade Not Found
 */
class GradeNotFoundException(id: String) : RuntimeException("Grade not found with id: $id")

/**
 * Domain Exception - Invalid Grade
 */
class InvalidGradeException(message: String) : RuntimeException(message)

/**
 * Domain Exception - Invalid Filter
 */
class InvalidFilterException(message: String) : RuntimeException(message)

/**
 * Domain Exception - Invalid Location
 */
class InvalidLocationException(message: String) : RuntimeException(message)

/**
 * Domain Exception - Invalid Date Range
 */
class InvalidDateRangeException(message: String) : RuntimeException(message)
