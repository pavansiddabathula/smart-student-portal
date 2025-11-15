package com.techcode.studentmgmt.service.impl;




import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.techcode.studentmgmt.dto.requestdto.LoginRequest;
import com.techcode.studentmgmt.dto.responsedto.LoginResponse;
import com.techcode.studentmgmt.entity.AdminInfo;
import com.techcode.studentmgmt.entity.StudentInfo;
import com.techcode.studentmgmt.repository.AdminRepository;
import com.techcode.studentmgmt.repository.StudentRepository;
import com.techcode.studentmgmt.service.AuthService;
import com.techcode.studentmgmt.utils.JwtUtilBackend;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtilBackend jwtUtil;

    // ---------------------------------------
    //              ADMIN LOGIN
    // ---------------------------------------
    @Override
    public LoginResponse loginAdmin(LoginRequest request) {

        String identifier = request.getUsernameOrEmail();
        log.info("Admin login attempt: {}", identifier);

        Optional<AdminInfo> adminOpt =
                adminRepository.findByUsername(identifier);

        if (adminOpt.isEmpty()) {
            adminOpt = adminRepository.findByEmail(identifier);
        }

        if (adminOpt.isEmpty()) {
            throw new RuntimeException("Admin not found");
        }

        AdminInfo admin = adminOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new RuntimeException("Invalid admin credentials");
        }

        String token = jwtUtil.createToken(admin.getUsername(), admin.getRole(), admin.getId());

        return LoginResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .role(admin.getRole())
                .token(token)
                .build();
    }

    // ---------------------------------------
    //              STUDENT LOGIN
    // ---------------------------------------
    @Override
    public LoginResponse loginStudent(LoginRequest request) {

        String identifier = request.getUsernameOrEmail();
        log.info("Student login attempt: {}", identifier);

        Optional<StudentInfo> studentOpt =
                studentRepository.findByUsername(identifier);

        if (studentOpt.isEmpty()) {
            studentOpt = studentRepository.findByEmailIgnoreCase(identifier);
        }

        if (studentOpt.isEmpty()) {
            throw new RuntimeException("Student not found");
        }

        StudentInfo student = studentOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new RuntimeException("Invalid student credentials");
        }

        String token = jwtUtil.createToken(student.getUsername(), student.getRole(), student.getId());

        return LoginResponse.builder()
                .id(student.getId())
                .username(student.getUsername())
                .role(student.getRole())
                .token(token)
                .build();
    }
}
