package com.example.courseselection.repository;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.Enrollment;
import com.example.courseselection.domain.EnrollmentStatus;
import com.example.courseselection.domain.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentAndCourse(UserAccount student, Course course);

    @Override
    @EntityGraph(attributePaths = {"student", "course", "course.teacher"})
    Optional<Enrollment> findById(Long id);

    @EntityGraph(attributePaths = {"course", "course.teacher"})
    List<Enrollment> findByStudentAndStatusOrderByCourse_WeekdayAscCourse_StartSectionAsc(
            UserAccount student, EnrollmentStatus status);

    @EntityGraph(attributePaths = {"student", "course", "course.teacher"})
    List<Enrollment> findByCourseAndStatusOrderByStudent_FullNameAsc(Course course, EnrollmentStatus status);

    long countByCourseAndStatus(Course course, EnrollmentStatus status);
}
