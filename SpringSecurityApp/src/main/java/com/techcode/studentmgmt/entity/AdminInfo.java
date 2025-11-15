package com.techcode.studentmgmt.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Admin")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false)
    private String surname;

    @Column(length = 50, nullable = false)
    private String name;

    @Column(length = 100, nullable = false, unique = true)
    private String email;

    @Column(length = 30, nullable = false, unique = true)
    private String username;

    @Column(length = 10)
    private String phoneNumber;

    @Column(length = 100, nullable = false)
    private String password;

    @Transient
    private String confirmPassword;
    @Builder.Default
    @Column(length = 20, nullable = false)
    private String role = "ADMIN"; // default role
    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now(); // automatically set timestamp
}
