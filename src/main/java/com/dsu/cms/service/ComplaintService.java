package com.dsu.cms.service;

import com.dsu.cms.entity.Complaint;
import com.dsu.cms.entity.Student;
import com.dsu.cms.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComplaintService {
    @Autowired
    private ComplaintRepository complaintRepository;

    public Complaint addComplaint(Complaint complaint, Student student) {
        complaint.setStudent(student);
        complaint.setStatus("Pending");
        if(complaint.getPriority() == null) complaint.setPriority("Low");
        return complaintRepository.save(complaint);
    }

    public Complaint addFacultyComplaint(Complaint complaint, com.dsu.cms.entity.Faculty faculty) {
        complaint.setFaculty(faculty);
        complaint.setStatus("Pending");
        if(complaint.getPriority() == null) complaint.setPriority("Low");
        return complaintRepository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public List<Complaint> getComplaintsByStudent(Long studentId) {
        return complaintRepository.findByStudentId(studentId);
    }

    public List<Complaint> getComplaintsByFaculty(Long facultyId) {
        return complaintRepository.findByFacultyId(facultyId);
    }

    public Complaint getComplaintById(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
    }

    public Complaint updateComplaint(Long id, Complaint updated) {
        Complaint existing = getComplaintById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setPriority(updated.getPriority());
        return complaintRepository.save(existing);
    }

    public void deleteComplaint(Long id) {
        complaintRepository.deleteById(id);
    }

    public Complaint updateStatus(Long id, String status) {
        Complaint existing = getComplaintById(id);
        existing.setStatus(status);
        return complaintRepository.save(existing);
    }
}
