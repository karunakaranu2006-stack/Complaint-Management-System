package com.dsu.cms.controller;

import com.dsu.cms.entity.Complaint;
import com.dsu.cms.entity.Student;
import com.dsu.cms.service.ComplaintService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private ComplaintService complaintService;

    private Student getLoggedInStudent(HttpSession session) {
        return (Student) session.getAttribute("loggedInStudent");
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/login";
        model.addAttribute("student", student);
        model.addAttribute("complaints", complaintService.getComplaintsByStudent(student.getId()));
        return "student-dashboard";
    }

    @PostMapping("/complaint")
    public String addComplaint(@ModelAttribute Complaint complaint, 
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile, 
                               HttpSession session) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/login";
        
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String base64Image = Base64.getEncoder().encodeToString(imageFile.getBytes());
                String mimeType = imageFile.getContentType();
                complaint.setProofImage("data:" + mimeType + ";base64," + base64Image);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        complaintService.addComplaint(complaint, student);
        return "redirect:/student/dashboard";
    }

    @PostMapping("/complaint/update/{id}")
    public String updateComplaint(@PathVariable Long id, @ModelAttribute Complaint complaint, HttpSession session) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/login";
        Complaint existing = complaintService.getComplaintById(id);
        if (existing.getStudent().getId().equals(student.getId()) && "Pending".equals(existing.getStatus())) {
            complaintService.updateComplaint(id, complaint);
        }
        return "redirect:/student/dashboard";
    }

    @GetMapping("/complaint/delete/{id}")
    public String deleteComplaint(@PathVariable Long id, HttpSession session) {
        Student student = getLoggedInStudent(session);
        if (student == null) return "redirect:/login";
        Complaint existing = complaintService.getComplaintById(id);
        if (existing.getStudent().getId().equals(student.getId())) {
            complaintService.deleteComplaint(id);
        }
        return "redirect:/student/dashboard";
    }
}
