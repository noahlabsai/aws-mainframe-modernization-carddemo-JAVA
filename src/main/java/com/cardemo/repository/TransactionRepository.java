package com.cardemo.repository;

import com.cardemo.model.TransactionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for TRANSACTION VSAM file operations.
 * Replaces COBOL READ/WRITE on TRANFILE and DALYTRAN.
 */
@Repository
public interface TransactionRepository extends JpaRepository<TransactionRecord, String> {

    List<TransactionRecord> findByTranCardNum(String cardNum);

    Page<TransactionRecord> findByTranCardNum(String cardNum, Pageable pageable);

    @Query("SELECT t FROM TransactionRecord t WHERE t.tranTypeCd = :typeCd")
    List<TransactionRecord> findByTypeCd(@Param("typeCd") String typeCd);

    @Query("SELECT t FROM TransactionRecord t WHERE t.tranCardNum = :cardNum " +
           "ORDER BY t.tranId")
    List<TransactionRecord> findByCardNumOrdered(@Param("cardNum") String cardNum);

    /** COBOL: STARTBR TRANSACT RIDFLD(HIGH-VALUES) GTEQ, READPREV → highest key */
    Optional<TransactionRecord> findTopByOrderByTranIdDesc();
}
