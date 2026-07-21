package com.dsu.cms.service;

import com.dsu.cms.entity.Student;
import com.dsu.cms.repository.StudentRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {
    @Autowired
    private StudentRepository studentRepository;

    public Student registerStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        if (student.getRegisterNumber() != null && !student.getRegisterNumber().isEmpty() 
            && studentRepository.existsByRegisterNumber(student.getRegisterNumber())) {
            throw new RuntimeException("Register number already registered!");
        }
        student.setPassword(BCrypt.hashpw(student.getPassword(), BCrypt.gensalt()));
        return studentRepository.save(student);
    }

    public Student loginStudent(String loginId, String password) {
        Student student = studentRepository.findByEmailOrRegisterNumber(loginId, loginId)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (BCrypt.checkpw(password, student.getPassword())) {
            return student;
        }
        throw new RuntimeException("Invalid credentials");
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}
