package com.cardemo.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class DisGroupRecordTest {
    @Test void testInstantiation() { assertNotNull(new DisGroupRecord()); }
    @Test void testClassExists() { assertDoesNotThrow(() -> Class.forName("com.cardemo.model.DisGroupRecord")); }
}
