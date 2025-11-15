package com.techcode.studentmgmt.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.techcode.studentmgmt.dto.requestdto.AdminRequest;
import com.techcode.studentmgmt.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;

@Validated
@RestController
@RequestMapping("/api/admins")
@Slf4j
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ✅ PUBLIC API (Gateway allows without token)
    @PostMapping("/register")
    public ResponseEntity<?> registerAdmin(@RequestBody AdminRequest request) {
        log.info("AdminController::registerAdmin called");
        return adminService.registerAdmin(request);
    }

    // ⛔ ONLY ADMIN CAN ACCESS THIS
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllAdmins() {
        log.info("AdminController::getAllAdmins called");
        return adminService.getAllAdmins();
    }

    // ⛔ ONLY ADMIN CAN SEARCH ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getAdminByUsername(@PathVariable String username) {
        log.info("AdminController::getAdminByUsername called:{}", username);
        return adminService.getAdminByUsername(username);
    }

    // ⛔ ONLY ADMIN CAN SEARCH ADMIN BY EMAIL
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/email/{email}")
    public ResponseEntity<?> getAdminByEmail(@PathVariable String email) {
        log.info("AdminController::getAdminByEmail called");
        return adminService.getAdminByEmail(email);
    }

    // ⛔ ONLY ADMIN CAN DELETE ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{username}")
    public ResponseEntity<?> deleteAdmin(@PathVariable String username) {
        log.info("AdminController::deleteAdmin called");
        return adminService.deleteAdminByUsername(username);
    }

    // ⛔ ONLY ADMIN CAN UPDATE ADMIN
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update/{username}")
    public ResponseEntity<?> updateAdmin(
            @PathVariable String username,
            @RequestBody AdminRequest request) {
        log.info("AdminController::updateAdmin called");
        return adminService.updateAdminByUsername(username, request);
    }
}
