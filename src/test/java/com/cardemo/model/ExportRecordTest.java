package com.cardemo.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ExportRecordTest {
    @Test void testInstantiation() { assertNotNull(new ExportRecord()); }
    @Test void testClassExists() { assertDoesNotThrow(() -> Class.forName("com.cardemo.model.ExportRecord")); }
}
