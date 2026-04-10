package com.cardemo.repository;

import com.cardemo.model.DisGroupRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for DIS-GROUP VSAM file operations.
 * Replaces COBOL READ/WRITE on DISCGRP.
 */
@Repository
public interface DisGroupRepository
        extends JpaRepository<DisGroupRecord, DisGroupRecord.DisGroupKey> {

    List<DisGroupRecord> findByDisAcctGroupId(String groupId);
}
