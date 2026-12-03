package com.example.studentrecords.util

fun validateStudent(
    name: String,
    course: String,
    yearText: String
): String? {
    if (name.isBlank()) {
        return "Student name is required."
    }

    if (course.isBlank()) {
        return "Course is required."
    }

    val year = yearText.toIntOrNull()

    if (year == null || year !in 1..5) {
        return "Year level must be a number from 1 to 5."
    }

    return null
}