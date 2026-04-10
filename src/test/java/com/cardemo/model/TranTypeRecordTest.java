package com.cardemo.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class TranTypeRecordTest {
    @Test void testInstantiation() { assertNotNull(new TranTypeRecord()); }
    @Test void testClassExists() { assertDoesNotThrow(() -> Class.forName("com.cardemo.model.TranTypeRecord")); }
}
