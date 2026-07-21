package com.dsu.cms.controller;

import com.dsu.cms.entity.Complaint;
import com.dsu.cms.entity.Faculty;
import com.dsu.cms.service.ComplaintService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    @Autowired
    private ComplaintService complaintService;

    private Faculty getLoggedInFaculty(HttpSession session) {
        return (Faculty) session.getAttribute("loggedInFaculty");
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Faculty faculty = getLoggedInFaculty(session);
        if (faculty == null) return "redirect:/login";
        model.addAttribute("faculty", faculty);
        model.addAttribute("complaints", complaintService.getComplaintsByFaculty(faculty.getId()));
        return "faculty-dashboard";
    }

    @PostMapping("/complaint")
    public String addComplaint(@ModelAttribute Complaint complaint, 
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile, 
                               HttpSession session) {
        Faculty faculty = getLoggedInFaculty(session);
        if (faculty == null) return "redirect:/login";
        
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String base64Image = Base64.getEncoder().encodeToString(imageFile.getBytes());
                String mimeType = imageFile.getContentType();
                complaint.setProofImage("data:" + mimeType + ";base64," + base64Image);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        complaintService.addFacultyComplaint(complaint, faculty);
        return "redirect:/faculty/dashboard";
    }

    @PostMapping("/complaint/update/{id}")
    public String updateComplaint(@PathVariable Long id, @ModelAttribute Complaint complaint, HttpSession session) {
        Faculty faculty = getLoggedInFaculty(session);
        if (faculty == null) return "redirect:/login";
        Complaint existing = complaintService.getComplaintById(id);
        if (existing.getFaculty() != null && existing.getFaculty().getId().equals(faculty.getId()) && "Pending".equals(existing.getStatus())) {
            complaintService.updateComplaint(id, complaint);
        }
        return "redirect:/faculty/dashboard";
    }

    @GetMapping("/complaint/delete/{id}")
    public String deleteComplaint(@PathVariable Long id, HttpSession session) {
        Faculty faculty = getLoggedInFaculty(session);
        if (faculty == null) return "redirect:/login";
        Complaint existing = complaintService.getComplaintById(id);
        if (existing.getFaculty() != null && existing.getFaculty().getId().equals(faculty.getId())) {
            complaintService.deleteComplaint(id);
        }
        return "redirect:/faculty/dashboard";
    }
}
