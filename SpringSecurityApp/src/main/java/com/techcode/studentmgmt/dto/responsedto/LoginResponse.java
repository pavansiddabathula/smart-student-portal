package com.techcode.studentmgmt.dto.responsedto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginResponse {
    private Long id;
    private String username;
    private String role;
    private String token;
}
