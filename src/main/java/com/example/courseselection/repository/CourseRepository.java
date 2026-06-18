package com.example.courseselection.repository;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCode(String code);

    boolean existsByCode(String code);

    @EntityGraph(attributePaths = "teacher")
    List<Course> findAllByOrderByCodeAsc();

    @EntityGraph(attributePaths = "teacher")
    List<Course> findByPublishedTrueOrderByCodeAsc();

    @EntityGraph(attributePaths = "teacher")
    List<Course> findByTeacherOrderByCodeAsc(UserAccount teacher);
}
