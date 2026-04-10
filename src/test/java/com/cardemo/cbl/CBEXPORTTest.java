package com.cardemo.cbl;

import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CBEXPORTTest {

    private CBEXPORT.IndexedFileReader<Map<String,Object>> mockReader(List<Map<String,Object>> data) {
        return new CBEXPORT.IndexedFileReader<>() {
            int idx = 0;
            public Map<String,Object> readNext() { return idx < data.size() ? data.get(idx++) : null; }
            public boolean isEof() { return idx >= data.size(); }
            public void open() {}
            public void close() {}
            public String getStatus() { return "00"; }
        };
    }

    private CBEXPORT.IndexedFileWriter mockWriter() {
        return new CBEXPORT.IndexedFileWriter() {
            final List<Map<String,Object>> written = new ArrayList<>();
            public void open() {}
            public void write(Map<String,Object> r) { written.add(r); }
            public void close() {}
            public String getStatus() { return "00"; }
        };
    }

    @Test void testInstantiation() {
        var empty = mockReader(List.of());
        var writer = mockWriter();
        CBEXPORT prog = new CBEXPORT(empty, empty, empty, empty, empty, writer);
        assertNotNull(prog);
    }

    @Test void testExecuteEmptyFiles() {
        var empty = mockReader(List.of());
        var writer = mockWriter();
        CBEXPORT prog = new CBEXPORT(empty, empty, empty, empty, empty, writer);
        assertDoesNotThrow(prog::execute);
    }

    @Test void testExecuteWithOneCustomer() {
        Map<String,Object> cust = new HashMap<>();
        cust.put("CUST-ID", 1L);
        cust.put("CUST-FIRST-NAME", "JOHN");
        cust.put("CUST-LAST-NAME", "DOE");
        var custReader = mockReader(List.of(cust));
        var empty = mockReader(List.of());
        var writer = mockWriter();
        CBEXPORT prog = new CBEXPORT(custReader, empty, empty, empty, empty, writer);
        assertDoesNotThrow(prog::execute);
    }
}
