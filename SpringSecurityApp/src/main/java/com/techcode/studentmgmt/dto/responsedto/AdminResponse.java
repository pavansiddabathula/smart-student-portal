package com.techcode.studentmgmt.dto.responsedto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminResponse {

    private Long id;
    private String name;
    private String surname;
    private String email;
    private String username;
    private String phoneNumber;
    private String role;          // Optional: you can include role if needed
   
    private LocalDateTime createdAt;
}
