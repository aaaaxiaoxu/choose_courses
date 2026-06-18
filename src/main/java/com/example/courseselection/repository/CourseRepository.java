package com.example.courseselection.repository;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCode(String code);

    boolean existsByCode(String code);

    List<Course> findByPublishedTrueOrderByCodeAsc();

    List<Course> findByTeacherOrderByCodeAsc(UserAccount teacher);
}
