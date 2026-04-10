package com.cardemo.repository;

import com.cardemo.model.CardRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for CARD VSAM file operations.
 * Replaces COBOL READ/WRITE/REWRITE/DELETE on CARDFILE.
 */
@Repository
public interface CardRepository extends JpaRepository<CardRecord, String> {

    List<CardRecord> findByCardAcctId(long acctId);

    Page<CardRecord> findByCardAcctId(long acctId, Pageable pageable);

    List<CardRecord> findByCardActiveStatus(String status);
}
