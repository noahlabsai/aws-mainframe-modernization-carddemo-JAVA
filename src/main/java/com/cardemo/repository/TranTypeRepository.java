package com.cardemo.repository;

import com.cardemo.model.TranTypeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for TRAN-TYPE VSAM file operations.
 * Replaces COBOL READ/WRITE on TRANTYPE.
 */
@Repository
public interface TranTypeRepository extends JpaRepository<TranTypeRecord, String> {
}
