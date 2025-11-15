package com.techcode.studentmgmt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techcode.studentmgmt.entity.AdminInfo;

public interface AdminRepository extends JpaRepository<AdminInfo, Long> {

    Optional<AdminInfo> findByUsername(String username);

    Optional<AdminInfo> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    void deleteByUsername(String username);
}
