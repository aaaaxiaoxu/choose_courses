package com.example.courseselection.web;

import com.example.courseselection.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserAccountRepository users;

    public DashboardController(UserAccountRepository users) {
        this.users = users;
    }

    @GetMapping("/")
    String index() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    String dashboard(Authentication authentication) {
        return users.findByUsername(authentication.getName())
                .map(user -> "redirect:" + user.getRole().getHomePath())
                .orElse("redirect:/login");
    }

    @GetMapping("/student")
    String studentHome() {
        return "student/home";
    }

    @GetMapping("/teacher")
    String teacherHome() {
        return "teacher/home";
    }

    @GetMapping("/admin")
    String adminHome() {
        return "admin/home";
    }
}
