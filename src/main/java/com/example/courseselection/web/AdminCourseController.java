package com.example.courseselection.web;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.Role;
import com.example.courseselection.domain.SelectionNotice;
import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.CourseRepository;
import com.example.courseselection.repository.SelectionNoticeRepository;
import com.example.courseselection.repository.UserAccountRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminCourseController {

    private final CourseRepository courses;
    private final UserAccountRepository users;
    private final SelectionNoticeRepository notices;

    public AdminCourseController(
            CourseRepository courses,
            UserAccountRepository users,
            SelectionNoticeRepository notices) {
        this.courses = courses;
        this.users = users;
        this.notices = notices;
    }

    @GetMapping("/courses")
    String courses(Model model) {
        model.addAttribute("courses", courses.findAllByOrderByCodeAsc());
        model.addAttribute("teachers", users.findByRoleOrderByFullNameAsc(Role.TEACHER));
        return "admin/courses";
    }

    @PostMapping("/courses")
    String createCourse(
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam Long teacherId,
            @RequestParam int credit,
            @RequestParam int capacity,
            @RequestParam String weekday,
            @RequestParam int startSection,
            @RequestParam int endSection,
            @RequestParam String semester,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String notice,
            @RequestParam(required = false, defaultValue = "false") boolean published,
            RedirectAttributes redirectAttributes) {
        try {
            if (!StringUtils.hasText(code) || !StringUtils.hasText(name) || !StringUtils.hasText(semester)) {
                throw new IllegalArgumentException("课程代码、名称和学期不能为空");
            }
            if (courses.existsByCode(code.trim())) {
                throw new IllegalArgumentException("课程代码已存在");
            }
            if (startSection > endSection) {
                throw new IllegalArgumentException("开始节次不能大于结束节次");
            }
            UserAccount teacher = users.findById(teacherId)
                    .orElseThrow(() -> new IllegalArgumentException("教师不存在"));
            if (teacher.getRole() != Role.TEACHER) {
                throw new IllegalArgumentException("课程必须分配给教师账号");
            }

            Course course = new Course(
                    code.trim(),
                    name.trim(),
                    teacher,
                    credit,
                    capacity,
                    weekday.trim(),
                    startSection,
                    endSection,
                    semester.trim());
            course.setLocation(StringUtils.hasText(location) ? location.trim() : null);
            course.setNotice(StringUtils.hasText(notice) ? notice.trim() : null);
            course.setPublished(published);
            courses.save(course);
            redirectAttributes.addFlashAttribute("success", "课程已录入");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/courses";
    }

    @PostMapping("/courses/{id}/toggle")
    String toggleCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Course course = courses.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("课程不存在"));
            course.setPublished(!course.isPublished());
            courses.save(course);
            redirectAttributes.addFlashAttribute("success", course.isPublished() ? "课程已发布" : "课程已下架");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/courses";
    }

    @GetMapping("/notices")
    String notices(Model model) {
        model.addAttribute("notices", notices.findAllByOrderByPublishedAtDesc());
        return "admin/notices";
    }

    @PostMapping("/notices")
    String createNotice(
            @RequestParam String title,
            @RequestParam String content,
            RedirectAttributes redirectAttributes) {
        try {
            if (!StringUtils.hasText(title) || !StringUtils.hasText(content)) {
                throw new IllegalArgumentException("通知标题和内容不能为空");
            }
            notices.save(new SelectionNotice(title.trim(), content.trim()));
            redirectAttributes.addFlashAttribute("success", "选课通知已发布");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/notices";
    }

    @PostMapping("/notices/{id}/toggle")
    String toggleNotice(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            SelectionNotice notice = notices.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("通知不存在"));
            notice.setActive(!notice.isActive());
            notices.save(notice);
            redirectAttributes.addFlashAttribute("success", notice.isActive() ? "通知已启用" : "通知已停用");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/notices";
    }
}
