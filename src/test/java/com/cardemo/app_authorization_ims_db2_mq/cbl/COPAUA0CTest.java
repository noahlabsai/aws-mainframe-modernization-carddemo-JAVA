package com.cardemo.app_authorization_ims_db2_mq.cbl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COPAUA0CTest {

    @Test void testInstantiation() {
        assertDoesNotThrow(() -> Class.forName(
            "com.cardemo.app_authorization_ims_db2_mq.cbl.COPAUA0C"));
    }

    @Test void testInterfacesExist() {
        assertDoesNotThrow(() -> {
            Class.forName("com.cardemo.app_authorization_ims_db2_mq.cbl.COPAUA0C$ScreenIO");
            Class.forName("com.cardemo.app_authorization_ims_db2_mq.cbl.COPAUA0C$FileIO");
            Class.forName("com.cardemo.app_authorization_ims_db2_mq.cbl.COPAUA0C$ImsIO");
        });
    }
}
