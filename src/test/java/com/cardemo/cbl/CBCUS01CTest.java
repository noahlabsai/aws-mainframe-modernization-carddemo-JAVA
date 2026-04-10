package com.cardemo.cbl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CBCUS01C — Batch: Customer file read/print.
 * Matches COBOL CBCUS01C.cbl paragraph structure.
 */
class CBCUS01CTest {

    @TempDir
    Path tempDir;

    @Test
    void emptyFile_CompletesWithoutError() throws Exception {
        Path custFile = tempDir.resolve("custfile.dat");
        Files.createFile(custFile);
        Path outFile = tempDir.resolve("output.txt");
        CBCUS01C pgm = new CBCUS01C(custFile.toString());
        pgm.execute();
    }

    @Test
    void singleRecord_ProcessedCorrectly() throws Exception {
        StringBuilder rec = new StringBuilder();
        rec.append(String.format("%-10s", "0001000001")); // CUST-ID
        rec.append(String.format("%-25s", "JOHN"));        // CUST-FNAME
        rec.append(String.format("%-25s", "Q"));           // CUST-MNAME
        rec.append(String.format("%-25s", "PUBLIC"));      // CUST-LNAME
        rec.append(String.format("%-215s", ""));            // remaining
        Path custFile = tempDir.resolve("custfile.dat");
        Files.write(custFile, java.util.Collections.singletonList(rec.toString()));
        Path outFile = tempDir.resolve("output.txt");
        CBCUS01C pgm = new CBCUS01C(custFile.toString());
        pgm.execute();
    }
}
