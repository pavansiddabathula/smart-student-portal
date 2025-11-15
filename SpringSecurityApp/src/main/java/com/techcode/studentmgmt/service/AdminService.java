package com.techcode.studentmgmt.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.techcode.studentmgmt.dto.requestdto.AdminRequest;
import com.techcode.studentmgmt.dto.responsedto.AdminResponse;
import com.techcode.studentmgmt.entity.AdminInfo;
import com.techcode.studentmgmt.enums.ErrorCode;
import com.techcode.studentmgmt.exceptions.BusinessException;
import com.techcode.studentmgmt.modelmappers.AdminMapper;
import com.techcode.studentmgmt.repository.AdminRepository;
import com.techcode.studentmgmt.utils.AdminValidationUtil;
import com.techcode.studentmgmt.utils.ResponseBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final AdminRepository adminRepository;
    private final AdminValidationUtil validationUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /** Register a new admin */
    public ResponseEntity<?> registerAdmin(AdminRequest request) {
        log.info("AdminService::registerAdmin called with request: {}", request);

        validationUtil.validateAll(request, null);

        request.setPassword(encoder.encode(request.getPassword()));
        AdminInfo admin = AdminMapper.toEntity(request);
        admin = adminRepository.save(admin);

        AdminResponse response = AdminMapper.toResponse(admin);
        log.info("AdminService::registerAdmin success for adminId: {}", response.getId());
        return ResponseBuilder.success("Admin registered successfully", response);
    }

    /** Get all admins */
    public ResponseEntity<?> getAllAdmins() {
        log.info("AdminService::getAllAdmins called");
        List<AdminResponse> admins = adminRepository.findAll()
                .stream()
                .map(AdminMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseBuilder.success("All admins fetched successfully", admins);
    }

    /** Get admin by username */
    public ResponseEntity<?> getAdminByUsername(String username) {
    	
   
        log.info("AdminService::getAdminByUsername called for: {}", username);
        AdminInfo admin = adminRepository.findByUsername(username.trim())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        AdminResponse response = AdminMapper.toResponse(admin);
        return ResponseBuilder.success("Admin fetched successfully", response);
    }

    /** Delete admin by username */
    public ResponseEntity<?> deleteAdminByUsername(String username) {
        log.info("AdminService::deleteAdminByUsername called for: {}", username);
        AdminInfo admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        adminRepository.delete(admin);
        return ResponseBuilder.success("Admin deleted successfully");
    }
    /** Get admin by email */
    public ResponseEntity<?> getAdminByEmail(String email) {
        log.info("AdminService::getAdminByEmail called for: {}", email);
        AdminInfo admin = adminRepository.findByEmail(email.trim())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        AdminResponse response = AdminMapper.toResponse(admin);
        return ResponseBuilder.success("Admin fetched successfully", response);
    }


    /** Update admin by username */
    public ResponseEntity<?> updateAdminByUsername(String username, AdminRequest request) {
        log.info("AdminService::updateAdminByUsername called for: {}", username);
        AdminInfo admin = adminRepository.findByUsername(username.trim())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        validationUtil.validateAll(request, admin.getId());

        admin.setName(request.getName());
        admin.setSurname(request.getSurname());
        admin.setEmail(request.getEmail());
        admin.setUsername(request.getUsername());
        admin.setPhoneNumber(request.getPhoneNumber());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            admin.setPassword(encoder.encode(request.getPassword()));
        }

        AdminInfo updated = adminRepository.save(admin);
        AdminResponse response = AdminMapper.toResponse(updated);
        return ResponseBuilder.success("Admin updated successfully",response);
    }

    /** Check if admin exists by username */
    public boolean existsByUsername(String username) {
        return adminRepository.existsByUsername(username);
    }

    /** Check if admin exists by email */
    public boolean existsByEmail(String email) {
        return adminRepository.existsByEmail(email);
    }
}
