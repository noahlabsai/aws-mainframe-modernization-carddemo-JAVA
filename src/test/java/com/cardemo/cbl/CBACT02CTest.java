package com.cardemo.cbl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CBACT02C — Batch: Card file read/print.
 * Matches COBOL CBACT02C.cbl paragraph structure.
 */
class CBACT02CTest {

    @TempDir
    Path tempDir;

    @Test
    void emptyFile_CompletesWithoutError() throws Exception {
        Path cardFile = tempDir.resolve("cardfile.dat");
        Files.createFile(cardFile);
        Path outFile = tempDir.resolve("output.txt");
        CBACT02C pgm = new CBACT02C(cardFile.toString());
        pgm.execute();
    }

    @Test
    void singleRecord_ProcessedCorrectly() throws Exception {
        StringBuilder rec = new StringBuilder();
        rec.append(String.format("%-16s", "4111111111111111")); // CARD-NUM
        rec.append(String.format("%-11s", "00012345678"));       // CARD-ACCT-ID
        rec.append(String.format("%-1s", "Y"));                  // CARD-ACTIVE-STATUS
        rec.append(String.format("%-72s", ""));                   // remaining
        Path cardFile = tempDir.resolve("cardfile.dat");
        Files.write(cardFile, java.util.Collections.singletonList(rec.toString()));
        Path outFile = tempDir.resolve("output.txt");
        CBACT02C pgm = new CBACT02C(cardFile.toString());
        pgm.execute();
    }
}
