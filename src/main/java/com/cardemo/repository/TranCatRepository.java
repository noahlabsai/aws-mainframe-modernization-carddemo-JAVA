package com.cardemo.repository;

import com.cardemo.model.TranCatRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for TRAN-CAT VSAM file operations.
 * Replaces COBOL READ/WRITE on TRANCATG.
 */
@Repository
public interface TranCatRepository
        extends JpaRepository<TranCatRecord, TranCatRecord.TranCatRecKey> {

    List<TranCatRecord> findByTranTypeCd(String typeCd);
}
