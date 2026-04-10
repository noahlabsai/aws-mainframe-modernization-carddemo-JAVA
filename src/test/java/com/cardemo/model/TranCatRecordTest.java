package com.cardemo.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TranCatRecordTest {
    @Test void testInstantiation() { assertNotNull(new TranCatRecord()); }
    @Test void testClassExists() { assertDoesNotThrow(() -> Class.forName("com.cardemo.model.TranCatRecord")); }
}
