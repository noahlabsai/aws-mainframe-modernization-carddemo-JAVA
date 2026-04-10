package com.cardemo.repository;

import com.cardemo.model.CardXrefRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for CARD-XREF VSAM file operations.
 * Replaces COBOL READ/WRITE on XREFFILE.
 */
@Repository
public interface CardXrefRepository extends JpaRepository<CardXrefRecord, String> {

    List<CardXrefRecord> findByXrefCustId(long custId);

    List<CardXrefRecord> findByXrefAcctId(long acctId);
}
