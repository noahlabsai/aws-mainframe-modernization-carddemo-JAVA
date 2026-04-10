package com.cardemo.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

/**
 * Tests for MenuService — verifies menu routing matches COBOL COMEN01C.
 */
class MenuServiceTest {

    private final MenuService menuService = new MenuService();

    @Test
    void userMenuHas11Options() {
        Map<String, MenuService.MenuOption> menu = menuService.getUserMenu();
        assertEquals(11, menu.size());
    }

    @Test
    void option01RoutesToCOACTVWC() {
        String pgm = menuService.resolveProgram("01", "U");
        assertEquals("COACTVWC", pgm);
    }

    @Test
    void option02RoutesToCOACTUPC() {
        String pgm = menuService.resolveProgram("02", "U");
        assertEquals("COACTUPC", pgm);
    }

    @Test
    void option06RoutesToCOTRN00C() {
        String pgm = menuService.resolveProgram("06", "U");
        assertEquals("COTRN00C", pgm);
    }

    @Test
    void option09RoutesToCOBIL00C() {
        String pgm = menuService.resolveProgram("09", "U");
        assertEquals("COBIL00C", pgm);
    }

    @Test
    void option11RoutesToCORPT00C() {
        String pgm = menuService.resolveProgram("11", "U");
        assertEquals("CORPT00C", pgm);
    }

    @Test
    void invalidSelectionReturnsEmpty() {
        String pgm = menuService.resolveProgram("99", "U");
        assertEquals("", pgm);
    }

    @Test
    void nullSelectionReturnsEmpty() {
        String pgm = menuService.resolveProgram(null, "U");
        assertEquals("", pgm);
    }
}
