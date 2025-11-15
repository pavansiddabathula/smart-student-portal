package com.techcode.studentmgmt.utils;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.techcode.studentmgmt.dto.requestdto.AdminRequest;
import com.techcode.studentmgmt.entity.AdminInfo;
import com.techcode.studentmgmt.exceptions.ValidationException;
import com.techcode.studentmgmt.repository.AdminRepository;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminValidationUtil {

    private final Validator validator;
    private final AdminRepository adminRepository;

    public Map<String, String> validateAll(AdminRequest request, Long currentAdminId) {
        Map<String, String> errors = new LinkedHashMap<>();

        // 1️⃣ DTO validation
        Set<ConstraintViolation<AdminRequest>> violations = validator.validate(request);
        for (ConstraintViolation<AdminRequest> v : violations) {
            errors.put(v.getPropertyPath().toString(), v.getMessage());
            log.warn("DTO validation failed - Field: {}, Message: {}", v.getPropertyPath(), v.getMessage());
        }

        // 2️⃣ Business validation: username & email duplicates
        Optional<AdminInfo> existingByUsername = adminRepository.findByUsername(request.getUsername());
        if (existingByUsername.isPresent() && (currentAdminId == null || !existingByUsername.get().getId().equals(currentAdminId))) {
            errors.put("username", "Username already exists");
        }

        Optional<AdminInfo> existingByEmail = adminRepository.findByEmail(request.getEmail());
        if (existingByEmail.isPresent() && (currentAdminId == null || !existingByEmail.get().getId().equals(currentAdminId))) {
            errors.put("email", "Email already exists");
        }

        // 3️⃣ Password match check
        if (request.getPassword() != null && request.getConfirmPassword() != null &&
                !request.getPassword().equals(request.getConfirmPassword())) {
            errors.put("confirmPassword", "Password and Confirm Password do not match");
        }

        // 4️⃣ Throw exception if any errors
        if (!errors.isEmpty()) {
            log.warn("Validation failed with errors: {}", errors);
            throw new ValidationException(errors);
        }

        log.info("Validation successful for admin request: {}", request);
        return errors;
    }
}
