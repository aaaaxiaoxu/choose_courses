package com.example.courseselection.config;

import com.example.courseselection.domain.Course;
import com.example.courseselection.domain.Enrollment;
import com.example.courseselection.domain.Role;
import com.example.courseselection.domain.SelectionNotice;
import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.CourseRepository;
import com.example.courseselection.repository.EnrollmentRepository;
import com.example.courseselection.repository.SelectionNoticeRepository;
import com.example.courseselection.repository.UserAccountRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(
            UserAccountRepository users,
            CourseRepository courses,
            EnrollmentRepository enrollments,
            SelectionNoticeRepository notices) {
        return args -> {
            if (users.count() > 0) {
                return;
            }

            PasswordEncoder encoder = new BCryptPasswordEncoder();

            UserAccount admin = new UserAccount("admin", encoder.encode("admin123"), "系统管理员", Role.ADMIN);
            admin.setEmail("admin@example.com");
            users.save(admin);

            UserAccount teacherLi = new UserAccount("teacher1", encoder.encode("teacher123"), "李老师", Role.TEACHER);
            teacherLi.setTeacherNo("T2026001");
            teacherLi.setEmail("teacher1@example.com");
            users.save(teacherLi);

            UserAccount teacherWang = new UserAccount("teacher2", encoder.encode("teacher123"), "王老师", Role.TEACHER);
            teacherWang.setTeacherNo("T2026002");
            teacherWang.setEmail("teacher2@example.com");
            users.save(teacherWang);

            UserAccount studentZhang = new UserAccount("student1", encoder.encode("student123"), "张三", Role.STUDENT);
            studentZhang.setStudentNo("S2026001");
            studentZhang.setEmail("student1@example.com");
            users.save(studentZhang);

            UserAccount studentLiu = new UserAccount("student2", encoder.encode("student123"), "刘思源", Role.STUDENT);
            studentLiu.setStudentNo("S2026002");
            studentLiu.setEmail("student2@example.com");
            users.save(studentLiu);

            Course java = new Course("CS101", "Java 程序设计", teacherLi, 3, 40, "周一", 1, 2, "2026 春季");
            java.setLocation("教学楼 A101");
            java.setNotice("本课程需要自带笔记本电脑，按周完成实验。");
            courses.save(java);

            Course database = new Course("CS205", "数据库系统", teacherLi, 3, 35, "周三", 3, 4, "2026 春季");
            database.setLocation("教学楼 B203");
            database.setNotice("课程包含 MySQL 实验和一次小组设计。");
            courses.save(database);

            Course english = new Course("GE110", "学术英语", teacherWang, 2, 45, "周五", 5, 6, "2026 春季");
            english.setLocation("综合楼 C305");
            english.setNotice("课堂展示计入平时成绩。");
            courses.save(english);

            Enrollment enrollment = new Enrollment(studentZhang, java);
            enrollment.setScore(new BigDecimal("92.00"));
            enrollments.save(enrollment);

            enrollments.save(new Enrollment(studentZhang, database));
            enrollments.save(new Enrollment(studentLiu, java));

            notices.save(new SelectionNotice("2026 春季选课通知", "选课开放时间为 2026-06-18 至 2026-06-30，请学生在容量范围内完成选课或退课。"));
        };
    }
}
