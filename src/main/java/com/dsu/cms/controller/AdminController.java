package com.dsu.cms.controller;

import com.dsu.cms.entity.Admin;
import com.dsu.cms.entity.Complaint;
import com.dsu.cms.entity.Faculty;
import com.dsu.cms.service.ComplaintService;
import com.dsu.cms.service.FacultyService;
import com.dsu.cms.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private FacultyService facultyService;

    private Admin getLoggedInAdmin(HttpSession session) {
        return (Admin) session.getAttribute("loggedInAdmin");
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        
        List<Complaint> allComplaints = complaintService.getAllComplaints();
        long pending = allComplaints.stream().filter(c -> "Pending".equals(c.getStatus())).count();
        long resolved = allComplaints.stream().filter(c -> "Resolved".equals(c.getStatus())).count();
        long inProgress = allComplaints.stream().filter(c -> "In Progress".equals(c.getStatus())).count();
        long rejected = allComplaints.stream().filter(c -> "Rejected".equals(c.getStatus())).count();

        model.addAttribute("totalComplaints", allComplaints.size());
        model.addAttribute("pendingComplaints", pending);
        model.addAttribute("resolvedComplaints", resolved);
        model.addAttribute("inProgressComplaints", inProgress);
        model.addAttribute("rejectedComplaints", rejected);
        model.addAttribute("complaints", allComplaints);
        
        return "admin-dashboard";
    }

    @PostMapping("/complaint/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status, HttpSession session) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        complaintService.updateStatus(id, status);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/students")
    public String manageStudents(HttpSession session, Model model) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        model.addAttribute("students", studentService.getAllStudents());
        return "admin-students";
    }

    @GetMapping("/student/delete/{id}")
    public String deleteStudent(@PathVariable Long id, HttpSession session) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        studentService.deleteStudent(id);
        return "redirect:/admin/students";
    }

    @GetMapping("/faculties")
    public String manageFaculties(HttpSession session, Model model) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        model.addAttribute("faculties", facultyService.getAllFaculties());
        return "admin-faculties";
    }

    @GetMapping("/faculty/delete/{id}")
    public String deleteFaculty(@PathVariable Long id, HttpSession session) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        facultyService.deleteFaculty(id);
        return "redirect:/admin/faculties";
    }

    @PostMapping("/faculty/register")
    public String registerFacultyByAdmin(@ModelAttribute Faculty faculty,
                                         HttpSession session, Model model) {
        Admin admin = getLoggedInAdmin(session);
        if (admin == null) return "redirect:/login";
        try {
            facultyService.registerFaculty(faculty);
            model.addAttribute("successMsg", "Faculty '" + faculty.getFullName() + "' registered successfully!");
        } catch (RuntimeException e) {
            model.addAttribute("errorMsg", e.getMessage());
        }
        model.addAttribute("faculties", facultyService.getAllFaculties());
        return "admin-faculties";
    }
}
