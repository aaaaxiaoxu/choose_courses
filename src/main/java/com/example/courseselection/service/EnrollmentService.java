package com.example.courseselection.service;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.Enrollment;
import com.example.courseselection.domain.EnrollmentStatus;
import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.CourseRepository;
import com.example.courseselection.repository.EnrollmentRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public EnrollmentService(CourseRepository courses, EnrollmentRepository enrollments) {
        this.courses = courses;
        this.enrollments = enrollments;
    }

    @Transactional(readOnly = true)
    public List<CourseSelectionRow> listCourseRows(UserAccount student) {
        Set<Long> enrolledCourseIds = activeEnrollments(student).stream()
                .map(enrollment -> enrollment.getCourse().getId())
                .collect(Collectors.toSet());

        return courses.findByPublishedTrueOrderByCodeAsc().stream()
                .map(course -> {
                    long enrolledCount = enrollments.countByCourseAndStatus(course, EnrollmentStatus.ENROLLED);
                    return new CourseSelectionRow(
                            course,
                            enrolledCourseIds.contains(course.getId()),
                            enrolledCount,
                            enrolledCount >= course.getCapacity());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Enrollment> activeEnrollments(UserAccount student) {
        return enrollments.findByStudentAndStatusOrderByCourse_WeekdayAscCourse_StartSectionAsc(
                student, EnrollmentStatus.ENROLLED);
    }

    @Transactional
    public void enroll(UserAccount student, Long courseId) {
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("课程不存在"));
        if (!course.isPublished()) {
            throw new IllegalStateException("课程未发布，暂不能选课");
        }

        Enrollment existing = enrollments.findByStudentAndCourse(student, course).orElse(null);
        if (existing != null && existing.isActive()) {
            throw new IllegalStateException("你已经选择了该课程");
        }

        long enrolledCount = enrollments.countByCourseAndStatus(course, EnrollmentStatus.ENROLLED);
        if (enrolledCount >= course.getCapacity()) {
            throw new IllegalStateException("课程容量已满");
        }

        activeEnrollments(student).stream()
                .filter(enrollment -> overlaps(enrollment.getCourse(), course))
                .findFirst()
                .ifPresent(conflict -> {
                    throw new IllegalStateException("与已选课程《" + conflict.getCourse().getName() + "》时间冲突");
                });

        if (existing == null) {
            enrollments.save(new Enrollment(student, course));
            return;
        }

        existing.setStatus(EnrollmentStatus.ENROLLED);
        existing.setEnrolledAt(LocalDateTime.now());
        existing.setDroppedAt(null);
        enrollments.save(existing);
    }

    @Transactional
    public void drop(UserAccount student, Long courseId) {
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("课程不存在"));
        Enrollment enrollment = enrollments.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new IllegalStateException("你还没有选择该课程"));
        if (!enrollment.isActive()) {
            throw new IllegalStateException("该课程已经退选");
        }
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollment.setDroppedAt(LocalDateTime.now());
        enrollments.save(enrollment);
    }

    private boolean overlaps(Course first, Course second) {
        if (!first.getWeekday().equals(second.getWeekday())) {
            return false;
        }
        return first.getStartSection() <= second.getEndSection()
                && second.getStartSection() <= first.getEndSection();
    }
}
