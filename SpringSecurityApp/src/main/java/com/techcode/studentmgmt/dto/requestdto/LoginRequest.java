package com.techcode.studentmgmt.dto.requestdto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginRequest {
    private String usernameOrEmail; // allow username or email
    private String password;
}
