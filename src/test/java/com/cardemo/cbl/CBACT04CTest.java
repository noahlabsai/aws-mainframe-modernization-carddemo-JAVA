package com.cardemo.cbl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

class CBACT04CTest {

    @TempDir Path tempDir;

    private Path tcatbal, xref, discgrp, acct, transact;

    @BeforeEach
    void setup() throws Exception {
        tcatbal = tempDir.resolve("tcatbal.dat");
        xref = tempDir.resolve("xref.dat");
        discgrp = tempDir.resolve("discgrp.dat");
        acct = tempDir.resolve("acct.dat");
        transact = tempDir.resolve("transact.dat");
        Files.createFile(tcatbal);
        Files.createFile(xref);
        Files.createFile(discgrp);
        Files.createFile(acct);
    }

    @Test void testInstantiation() {
        CBACT04C prog = new CBACT04C(
            tcatbal.toString(), xref.toString(), discgrp.toString(),
            acct.toString(), transact.toString(), "2024-01-01");
        assertNotNull(prog);
    }

    @Test void testExecuteEmptyFiles() {
        CBACT04C prog = new CBACT04C(
            tcatbal.toString(), xref.toString(), discgrp.toString(),
            acct.toString(), transact.toString(), "2024-01-01");
        assertDoesNotThrow(prog::execute);
    }

    @Test void testNullParmDateDefaulted() {
        CBACT04C prog = new CBACT04C(
            tcatbal.toString(), xref.toString(), discgrp.toString(),
            acct.toString(), transact.toString(), null);
        assertDoesNotThrow(prog::execute);
    }
}
