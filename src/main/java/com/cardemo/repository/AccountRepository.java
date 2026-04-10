package com.cardemo.repository;

import com.cardemo.model.AccountRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for ACCOUNT VSAM file operations.
 * Replaces COBOL READ/WRITE/REWRITE/DELETE on ACCTFILE.
 */
@Repository
public interface AccountRepository extends JpaRepository<AccountRecord, Long> {

    List<AccountRecord> findByAcctActiveStatus(String status);

    Page<AccountRecord> findByAcctIdGreaterThanEqual(long acctId, Pageable pageable);

    @Query("SELECT a FROM AccountRecord a WHERE a.acctGroupId = :groupId")
    List<AccountRecord> findByGroupId(@Param("groupId") String groupId);

    @Query("SELECT a FROM AccountRecord a WHERE a.acctAddrZip = :zip")
    List<AccountRecord> findByZip(@Param("zip") String zip);
}
