package com.shoestore.repository;

import com.shoestore.entity.PasswordResetOtp;
import com.shoestore.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtp> findTopByEmailAndRoleOrderByCreatedAtDesc(String email, Role role);
    void deleteByEmailAndRole(String email, Role role);
}
