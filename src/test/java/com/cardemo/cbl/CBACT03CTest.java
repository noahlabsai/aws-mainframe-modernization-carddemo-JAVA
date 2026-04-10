package com.cardemo.cbl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CBACT03C — Batch: Card cross-reference file read/print.
 * Matches COBOL CBACT03C.cbl paragraph structure.
 */
class CBACT03CTest {

    @TempDir
    Path tempDir;

    @Test
    void emptyFile_CompletesWithoutError() throws Exception {
        Path xrefFile = tempDir.resolve("xreffile.dat");
        Files.createFile(xrefFile);
        Path outFile = tempDir.resolve("output.txt");
        CBACT03C pgm = new CBACT03C(xrefFile.toString());
        pgm.execute();
    }

    @Test
    void singleRecord_ProcessedCorrectly() throws Exception {
        StringBuilder rec = new StringBuilder();
        rec.append(String.format("%-16s", "4111111111111111")); // XREF-CARD-NUM
        rec.append(String.format("%-11s", "00012345678"));       // XREF-ACCT-ID
        rec.append(String.format("%-10s", "0001000001"));        // XREF-CUST-ID
        rec.append(String.format("%-63s", ""));                   // remaining
        Path xrefFile = tempDir.resolve("xreffile.dat");
        Files.write(xrefFile, java.util.Collections.singletonList(rec.toString()));
        Path outFile = tempDir.resolve("output.txt");
        CBACT03C pgm = new CBACT03C(xrefFile.toString());
        pgm.execute();
    }
}
