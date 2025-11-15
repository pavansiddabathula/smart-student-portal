package com.techcode.studentmgmt.modelmappers;

import java.util.Set;

import com.techcode.studentmgmt.dto.requestdto.StudentRequest;
import com.techcode.studentmgmt.dto.responsedto.StudentResponse;
import com.techcode.studentmgmt.entity.StudentInfo;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StudentMapper {

    // Convert Request DTO → Entity
    public static StudentInfo toEntity(StudentRequest request) {
    	log.info("StudentMapper::Mapping StudentRequest to StudentInfo Entity: {}", request);
        StudentInfo studentInfo = StudentInfo.builder()
                .rollNumber(request.getRollNumber())
                .surname(request.getFirstName())
                .name(request.getLastName())
                .email(request.getEmail())
                .branch(request.getBranch())
                .username(request.getUsername())
                .password(request.getPassword())// encode password
                .phoneNumber(request.getPhoneNumber())
             
                .build();

        log.info("StudentMapper :: Completed StudentInfo Entity: {}", studentInfo);
        return studentInfo;
    }

    // Convert Entity → Response DTO
    public static StudentResponse toResponse(StudentInfo entity) {
    	log.info("StudentMapper::Mapping StudentInfo Entity to StudentResponse: {}", entity);
        StudentResponse response = StudentResponse.builder()
       		 .id(entity.getId())
				.rollNumber(entity.getRollNumber())
				.surname(entity.getSurname())
				.name(entity.getName())
				.email(entity.getEmail())
				.branch(entity.getBranch())
				.username(entity.getUsername())
				.phoneNumber(entity.getPhoneNumber())
				.build();
           	 
        log.info("StudentMapper::Mapped StudentResponse: {}", response);
        return response;
    }
}
