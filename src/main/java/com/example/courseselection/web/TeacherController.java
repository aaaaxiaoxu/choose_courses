package com.example.courseselection.web;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.Enrollment;
import com.example.courseselection.domain.EnrollmentStatus;
import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.CourseRepository;
import com.example.courseselection.repository.EnrollmentRepository;
import com.example.courseselection.service.CurrentUserService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final CurrentUserService currentUserService;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public TeacherController(
            CurrentUserService currentUserService,
            CourseRepository courses,
            EnrollmentRepository enrollments) {
        this.currentUserService = currentUserService;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    @GetMapping("/enrollments")
    String enrollments(Authentication authentication, @RequestParam(required = false) Long courseId, Model model) {
        UserAccount teacher = currentUserService.requireUser(authentication);
        Course selectedCourse = addTeacherCourseModel(teacher, courseId, model);
        if (selectedCourse != null) {
            model.addAttribute("enrollments", enrollments.findByCourseAndStatusOrderByStudent_FullNameAsc(
                    selectedCourse, EnrollmentStatus.ENROLLED));
        }
        return "teacher/enrollments";
    }

    @GetMapping("/grades")
    String grades(Authentication authentication, @RequestParam(required = false) Long courseId, Model model) {
        UserAccount teacher = currentUserService.requireUser(authentication);
        Course selectedCourse = addTeacherCourseModel(teacher, courseId, model);
        if (selectedCourse != null) {
            model.addAttribute("enrollments", enrollments.findByCourseAndStatusOrderByStudent_FullNameAsc(
                    selectedCourse, EnrollmentStatus.ENROLLED));
        }
        return "teacher/grades";
    }

    @PostMapping("/grades/{enrollmentId}")
    String updateGrade(
            @PathVariable Long enrollmentId,
            @RequestParam BigDecimal score,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        UserAccount teacher = currentUserService.requireUser(authentication);
        try {
            Enrollment enrollment = enrollments.findById(enrollmentId)
                    .orElseThrow(() -> new IllegalArgumentException("选课记录不存在"));
            if (!enrollment.getCourse().getTeacher().getId().equals(teacher.getId())) {
                throw new IllegalStateException("不能录入其他教师课程的成绩");
            }
            if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("成绩必须在 0 到 100 之间");
            }
            enrollment.setScore(score);
            enrollments.save(enrollment);
            redirectAttributes.addFlashAttribute("success", "成绩已保存");
            return "redirect:/teacher/grades?courseId=" + enrollment.getCourse().getId();
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/teacher/grades";
        }
    }

    private Course addTeacherCourseModel(UserAccount teacher, Long courseId, Model model) {
        List<Course> teacherCourses = courses.findByTeacherOrderByCodeAsc(teacher);
        Course selectedCourse = teacherCourses.stream()
                .filter(course -> courseId == null || course.getId().equals(courseId))
                .findFirst()
                .orElse(teacherCourses.isEmpty() ? null : teacherCourses.get(0));
        model.addAttribute("courses", teacherCourses);
        model.addAttribute("selectedCourse", selectedCourse);
        return selectedCourse;
    }
}
