package com.cardemo.cbl;

import org.junit.jupiter.api.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CBIMPORTTest {

    private CBIMPORT.SeqFileReader mockReader(List<Map<String,Object>> data) {
        return new CBIMPORT.SeqFileReader() {
            int idx = 0;
            public Map<String,Object> readNext() { return idx < data.size() ? data.get(idx++) : null; }
            public boolean isEof() { return idx >= data.size(); }
            public void open() {}
            public void close() {}
            public String getStatus() { return "00"; }
        };
    }

    private CBIMPORT.SeqFileWriter mockWriter() {
        return new CBIMPORT.SeqFileWriter() {
            final List<Map<String,Object>> written = new ArrayList<>();
            public void write(Map<String,Object> r) { written.add(r); }
            public void open() {}
            public void close() {}
            public String getStatus() { return "00"; }
        };
    }

    @Test void testInstantiation() {
        var r = mockReader(List.of());
        var w = mockWriter();
        CBIMPORT prog = new CBIMPORT(r, w, w, w, w, w, w);
        assertNotNull(prog);
    }

    @Test void testExecuteEmptyInput() {
        var r = mockReader(List.of());
        var w = mockWriter();
        CBIMPORT prog = new CBIMPORT(r, w, w, w, w, w, w);
        assertDoesNotThrow(prog::execute);
    }

    @Test void testExecuteWithCustomerRecord() {
        Map<String,Object> rec = new HashMap<>();
        rec.put("RECORD-TYPE", "C");
        rec.put("CUST-ID", 1L);
        var r = mockReader(List.of(rec));
        var w = mockWriter();
        CBIMPORT prog = new CBIMPORT(r, w, w, w, w, w, w);
        assertDoesNotThrow(prog::execute);
    }
}
