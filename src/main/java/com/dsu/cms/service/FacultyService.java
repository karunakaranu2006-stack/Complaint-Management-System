package com.dsu.cms.service;

import com.dsu.cms.entity.Faculty;
import com.dsu.cms.repository.FacultyRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FacultyService {
    @Autowired
    private FacultyRepository facultyRepository;

    public Faculty registerFaculty(Faculty faculty) {
        if (facultyRepository.existsByEmail(faculty.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        faculty.setPassword(BCrypt.hashpw(faculty.getPassword(), BCrypt.gensalt()));
        return facultyRepository.save(faculty);
    }

    public Faculty loginFaculty(String email, String password) {
        Faculty faculty = facultyRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        if (BCrypt.checkpw(password, faculty.getPassword())) {
            return faculty;
        }
        throw new RuntimeException("Invalid email or password");
    }

    public List<Faculty> getAllFaculties() {
        return facultyRepository.findAll();
    }

    public void deleteFaculty(Long id) {
        facultyRepository.deleteById(id);
    }
}
