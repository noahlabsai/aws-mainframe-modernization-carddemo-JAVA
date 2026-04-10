package com.cardemo.repository;

import com.cardemo.model.CustomerRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for CUSTOMER VSAM file operations.
 * Replaces COBOL READ/WRITE/REWRITE/DELETE on CUSTFILE.
 */
@Repository
public interface CustomerRepository extends JpaRepository<CustomerRecord, Long> {

    Page<CustomerRecord> findByCustIdGreaterThanEqual(long custId, Pageable pageable);

    List<CustomerRecord> findByCustLastNameContainingIgnoreCase(String lastName);

    List<CustomerRecord> findByCustAddrStateCd(String stateCd);
}
