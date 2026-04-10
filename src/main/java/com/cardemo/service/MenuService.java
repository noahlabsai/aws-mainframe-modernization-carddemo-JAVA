package com.cardemo.service;

import com.cardemo.cpy.COMEN02Y;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Translates COMEN01C.cbl (Main Menu) and COADM01C.cbl (Admin Menu).
 * Replaces CICS SEND MAP / RECEIVE MAP menu navigation.
 */
@Service
public class MenuService {

    /**
     * User menu options — loaded from COMEN02Y copybook (not hardcoded).
     * Matches COBOL: COPY COMEN02Y in WORKING-STORAGE.
     */
    private static final Map<String, MenuOption> USER_MENU = new LinkedHashMap<>();

    static {
        for (int i = 1; i <= COMEN02Y.CDEMO_MENU_OPT_COUNT; i++) {
            COMEN02Y.MenuOption opt = COMEN02Y.getOption(i);
            String code = String.format("%02d", opt.optNum);
            USER_MENU.put(code, new MenuOption(code, opt.optName.trim(), opt.pgmName.trim()));
        }
    }

    public Map<String, MenuOption> getUserMenu() {
        return Collections.unmodifiableMap(USER_MENU);
    }

    /**
     * Admin menu — loaded from COADM02Y copybook (not hardcoded).
     * Matches COBOL: COPY COADM02Y in COADM01C WORKING-STORAGE.
     */
    private static final Map<String, MenuOption> ADMIN_MENU = new LinkedHashMap<>();

    static {
        for (int i = 1; i <= com.cardemo.cpy.COADM02Y.CDEMO_ADMIN_OPT_COUNT; i++) {
            com.cardemo.cpy.COADM02Y.AdminOption opt = com.cardemo.cpy.COADM02Y.getOption(i);
            String code = String.format("%02d", opt.optNum);
            ADMIN_MENU.put(code, new MenuOption(code, opt.optName.trim(), opt.pgmName.trim()));
        }
    }

    public Map<String, MenuOption> getAdminMenu() {
        return Collections.unmodifiableMap(ADMIN_MENU);
    }

    /**
     * PROCESS-ENTER-KEY paragraph — route to selected program.
     * COBOL: Admins ('A') use COADM01C admin menu (COADM02Y options).
     *        Regular users ('U') use COMEN01C user menu (COMEN02Y options).
     */
    public String resolveProgram(String selection, String userType) {
        if ("A".equalsIgnoreCase(userType)) {
            MenuOption opt = ADMIN_MENU.get(selection);
            return opt != null ? opt.programName() : "";
        }
        MenuOption opt = USER_MENU.get(selection);
        return opt != null ? opt.programName() : "";
    }

    public record MenuOption(String code, String description, String programName) {}
}
