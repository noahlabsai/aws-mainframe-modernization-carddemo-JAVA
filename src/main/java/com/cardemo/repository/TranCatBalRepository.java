package com.cardemo.repository;

import com.cardemo.model.TranCatBalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for TRAN-CAT-BAL VSAM file operations.
 * Replaces COBOL READ/WRITE on TCATBALF.
 */
@Repository
public interface TranCatBalRepository
        extends JpaRepository<TranCatBalRecord, TranCatBalRecord.TranCatKey> {

    List<TranCatBalRecord> findByTrancatAcctId(long acctId);
}
