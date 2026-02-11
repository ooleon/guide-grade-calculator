package com.gradecalculator

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class GradeCalculatorApplication

fun main(args: Array<String>) {
    runApplication<GradeCalculatorApplication>(*args)
}