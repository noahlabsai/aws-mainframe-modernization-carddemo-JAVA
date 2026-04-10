package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COACTUPCTest {

    @Test void testInstantiation() {
        COACTUPC prog = new COACTUPC();
        assertNotNull(prog);
    }

    @Test void testCommareaInitialized() {
        COACTUPC prog = new COACTUPC();
        assertNotNull(prog.getCommarea());
    }

    @Test void testInitialReturnMsgEmpty() {
        COACTUPC prog = new COACTUPC();
        assertTrue(prog.getWsReturnMsg() == null || prog.getWsReturnMsg().isEmpty());
    }

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cbl.COACTUPC"));
    }

    @Test void testHasExecuteMethod() throws Exception {
        Class<?> c = Class.forName("com.cardemo.cbl.COACTUPC");
        boolean found = false;
        for (var m : c.getDeclaredMethods()) {
            if (m.getName().equals("execute")) { found = true; break; }
        }
        assertTrue(found, "COACTUPC should have an execute() method");
    }
}
