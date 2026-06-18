package com.example.courseselection.web;

import com.example.courseselection.domain.Role;
import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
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
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserAccountRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    String users(Model model) {
        model.addAttribute("students", users.findByRoleOrderByFullNameAsc(Role.STUDENT));
        model.addAttribute("teachers", users.findByRoleOrderByFullNameAsc(Role.TEACHER));
        return "admin/users";
    }

    @PostMapping
    String createUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String fullName,
            @RequestParam Role role,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String teacherNo,
            @RequestParam(required = false) String email,
            RedirectAttributes redirectAttributes) {
        try {
            if (role != Role.STUDENT && role != Role.TEACHER) {
                throw new IllegalArgumentException("管理员只能创建学生或教师账号");
            }
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password) || !StringUtils.hasText(fullName)) {
                throw new IllegalArgumentException("用户名、密码和姓名不能为空");
            }
            if (users.existsByUsername(username)) {
                throw new IllegalArgumentException("用户名已存在");
            }

            UserAccount account = new UserAccount(
                    username.trim(),
                    passwordEncoder.encode(password),
                    fullName.trim(),
                    role);
            account.setEmail(StringUtils.hasText(email) ? email.trim() : null);
            if (role == Role.STUDENT) {
                account.setStudentNo(StringUtils.hasText(studentNo) ? studentNo.trim() : null);
            }
            if (role == Role.TEACHER) {
                account.setTeacherNo(StringUtils.hasText(teacherNo) ? teacherNo.trim() : null);
            }
            users.save(account);
            redirectAttributes.addFlashAttribute("success", "账号创建成功");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle")
    String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            UserAccount account = users.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("账号不存在"));
            if (account.getRole() == Role.ADMIN) {
                throw new IllegalStateException("不能在这里停用管理员账号");
            }
            account.setEnabled(!account.isEnabled());
            users.save(account);
            redirectAttributes.addFlashAttribute("success", account.isEnabled() ? "账号已启用" : "账号已停用");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
