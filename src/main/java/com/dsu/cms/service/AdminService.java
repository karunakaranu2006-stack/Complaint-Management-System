package com.dsu.cms.service;

import com.dsu.cms.entity.Admin;
import com.dsu.cms.repository.AdminRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    @Autowired
    private AdminRepository adminRepository;

    public Admin loginAdmin(String username, String password) {
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));
        if (BCrypt.checkpw(password, admin.getPassword())) {
            return admin;
        }
        throw new RuntimeException("Invalid username or password");
    }
}
