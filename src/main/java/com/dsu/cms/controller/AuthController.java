package com.dsu.cms.controller;

import com.dsu.cms.entity.Admin;
import com.dsu.cms.entity.Student;
import com.dsu.cms.service.AdminService;
import com.dsu.cms.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private com.dsu.cms.service.FacultyService facultyService;

    @Autowired
    private AdminService adminService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String role, @RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        try {
            if ("STUDENT".equals(role)) {
                Student student = studentService.loginStudent(username, password);
                session.setAttribute("loggedInStudent", student);
                return "redirect:/student/dashboard";
            } else if ("FACULTY".equals(role)) {
                com.dsu.cms.entity.Faculty faculty = facultyService.loginFaculty(username, password);
                session.setAttribute("loggedInFaculty", faculty);
                return "redirect:/faculty/dashboard";
            } else if ("ADMIN".equals(role)) {
                Admin admin = adminService.loginAdmin(username, password);
                session.setAttribute("loggedInAdmin", admin);
                return "redirect:/admin/dashboard";
            }
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        return "register";
    }

    @PostMapping("/register")
    public String registerStudent(@ModelAttribute Student student, Model model) {
        try {
            studentService.registerStudent(student);
            model.addAttribute("success", "Registration successful! Please login.");
            return "login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("student", student);
            return "register";
        }
    }

    @GetMapping("/faculty-register")
    public String showFacultyRegistrationForm(Model model) {
        model.addAttribute("faculty", new com.dsu.cms.entity.Faculty());
        return "faculty-register";
    }

    @PostMapping("/faculty-register")
    public String registerFaculty(@ModelAttribute com.dsu.cms.entity.Faculty faculty, Model model) {
        try {
            facultyService.registerFaculty(faculty);
            model.addAttribute("success", "Faculty registration successful! Please login.");
            return "login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("faculty", faculty);
            return "faculty-register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
