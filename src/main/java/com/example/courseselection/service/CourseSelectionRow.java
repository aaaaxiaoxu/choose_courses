package com.example.courseselection.service;

import com.example.courseselection.domain.Course;

public record CourseSelectionRow(
        Course course,
        boolean enrolled,
        long enrolledCount,
        boolean full) {
}
