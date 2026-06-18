package com.example.courseselection.web;

import com.example.courseselection.domain.Enrollment;
import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.SelectionNoticeRepository;
import com.example.courseselection.service.CurrentUserService;
import com.example.courseselection.service.EnrollmentService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final CurrentUserService currentUserService;
    private final EnrollmentService enrollmentService;
    private final SelectionNoticeRepository notices;

    public StudentController(
            CurrentUserService currentUserService,
            EnrollmentService enrollmentService,
            SelectionNoticeRepository notices) {
        this.currentUserService = currentUserService;
        this.enrollmentService = enrollmentService;
        this.notices = notices;
    }

    @GetMapping("/profile")
    String profile() {
        return "student/profile";
    }

    @GetMapping("/courses")
    String courses(Authentication authentication, Model model) {
        UserAccount student = currentUserService.requireUser(authentication);
        model.addAttribute("rows", enrollmentService.listCourseRows(student));
        model.addAttribute("notices", notices.findByActiveTrueOrderByPublishedAtDesc());
        return "student/courses";
    }

    @PostMapping("/courses/{courseId}/enroll")
    String enroll(
            @PathVariable Long courseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        UserAccount student = currentUserService.requireUser(authentication);
        try {
            enrollmentService.enroll(student, courseId);
            redirectAttributes.addFlashAttribute("success", "选课成功");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/student/courses";
    }

    @PostMapping("/courses/{courseId}/drop")
    String drop(
            @PathVariable Long courseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        UserAccount student = currentUserService.requireUser(authentication);
        try {
            enrollmentService.drop(student, courseId);
            redirectAttributes.addFlashAttribute("success", "退课成功");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/student/courses";
    }

    @GetMapping("/schedule")
    String schedule(Authentication authentication, Model model) {
        UserAccount student = currentUserService.requireUser(authentication);
        model.addAttribute("enrollments", enrollmentService.activeEnrollments(student));
        return "student/schedule";
    }

    @GetMapping("/grades")
    String grades(Authentication authentication, Model model) {
        UserAccount student = currentUserService.requireUser(authentication);
        List<Enrollment> enrollments = enrollmentService.activeEnrollments(student);
        model.addAttribute("enrollments", enrollments);
        return "student/grades";
    }
}
