package com.cardemo.repository;

import com.cardemo.model.SecUserData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for SEC-USER VSAM file operations.
 * Replaces COBOL READ/WRITE on USRSEC file.
 */
@Repository
public interface SecUserRepository extends JpaRepository<SecUserData, String> {

    Optional<SecUserData> findBySecUsrId(String userId);

    List<SecUserData> findBySecUsrType(String userType);
}
