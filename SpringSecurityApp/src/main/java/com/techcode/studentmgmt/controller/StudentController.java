package com.techcode.studentmgmt.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.techcode.studentmgmt.dto.requestdto.StudentRequest;
import com.techcode.studentmgmt.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;

@Validated
@RestController
@RequestMapping("/api/students")
@Slf4j
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    // ✅ PUBLIC API (No authentication required)
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody StudentRequest request) {
        log.info("StudentController::registerStudent called");
        return studentService.registerStudent(request);
    }

    // ⛔ ONLY ADMIN CAN SEE ALL STUDENTS
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        log.info("StudentController::getAllStudents called");
        return studentService.getAllStudents();
    }

    // ⛔ ONLY ADMIN CAN VIEW ANY STUDENT BY USERNAME
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getStudentByUsername(@PathVariable String username) {
        log.info("StudentController::getStudentByUsername called");
        return studentService.getStudentByUsername(username);
    }

    // ⛔ ONLY ADMIN CAN VIEW ANY STUDENT BY ROLL NUMBER
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/roll/{rollNumber}")
    public ResponseEntity<?> getStudentByRollNumber(@PathVariable String rollNumber) {
        log.info("StudentController::getStudentByRollNumber called");
        return studentService.getStudentByRollNumber(rollNumber);
    }

    // ⛔ ONLY ADMIN CAN DELETE STUDENT
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{rollNumber}")
    public ResponseEntity<?> deleteStudent(@PathVariable String rollNumber) {
        log.info("StudentController::deleteStudent called");
        return studentService.deleteStudentByRollNumber(rollNumber);
    }

    // ⛔ ONLY ADMIN CAN UPDATE STUDENTS (OR add logic inside service for self-update)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{rollNumber}")
    public ResponseEntity<?> updateStudent(
            @PathVariable String rollNumber,
            @RequestBody StudentRequest request) {
        log.info("StudentController::updateStudent called");
        return studentService.updateStudentByRollNumber(rollNumber, request);
    }
}
