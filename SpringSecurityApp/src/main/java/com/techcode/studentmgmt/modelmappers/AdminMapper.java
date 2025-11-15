package com.techcode.studentmgmt.modelmappers;

import com.techcode.studentmgmt.dto.requestdto.AdminRequest;
import com.techcode.studentmgmt.dto.responsedto.AdminResponse;
import com.techcode.studentmgmt.entity.AdminInfo;

import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Builder
public class AdminMapper {

    // Request DTO → Entity
    public static AdminInfo toEntity(AdminRequest request) {
        log.info("AdminMapper::Mapping AdminRequest to AdminInfo Entity: {}", request);

        AdminInfo admin = AdminInfo.builder()
                .name(request.getName())
                .surname(request.getSurname())
                .email(request.getEmail())
                .username(request.getUsername())
                .password(request.getPassword())
                .phoneNumber(request.getPhoneNumber())
                // role and createdAt are handled by @Builder.Default
                .build();

        log.info("AdminMapper::Completed AdminInfo Entity: {}", admin);
        return admin;
    }

    // Entity → Response DTO
    public static AdminResponse toResponse(AdminInfo entity) {
        log.info("AdminMapper::Mapping AdminInfo Entity to AdminResponse: {}", entity);

        AdminResponse response = AdminResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .surname(entity.getSurname())
                .email(entity.getEmail())
                .username(entity.getUsername())
                .phoneNumber(entity.getPhoneNumber())
                .role(entity.getRole())
                .createdAt(entity.getCreatedAt())
                .build();

        log.info("AdminMapper::Mapped AdminResponse: {}", response);
        return response;
    }
}
