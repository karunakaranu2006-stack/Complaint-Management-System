package com.dsu.cms.repository;

import com.dsu.cms.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByStudentId(Long studentId);
    List<Complaint> findByFacultyId(Long facultyId);
    List<Complaint> findByStatus(String status);
}
