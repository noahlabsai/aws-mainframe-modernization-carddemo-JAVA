package com.cardemo.cpy;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Java translation of CSSTRPFY.cpy
 * PF key to screen/program mapping
 * Translates the EVALUATE TRUE structure for PF key handling
 */
public final class CSSTRPFY {

    private CSSTRPFY() {}

    /** PF key to program name mapping */
    private static final Map<String, String> PF_KEY_PROGRAM_MAP;

    static {
        Map<String, String> map = new HashMap<>();
        map.put("PF1",  "COSGN00C");  // Sign-on
        map.put("PF2",  "COMEN01C");  // Main menu
        map.put("PF3",  "COMEN01C");  // Exit to main menu
        map.put("PF4",  "COACTVWC");  // View account
        map.put("PF5",  "COACTUPC");  // Update account
        map.put("PF6",  "COCRDLIC");  // Card list
        map.put("PF7",  "");          // Page up (scroll)
        map.put("PF8",  "");          // Page down (scroll)
        map.put("PF9",  "COTRN00C");  // Transaction list
        map.put("PF10", "COTRN01C");  // View transaction
        map.put("PF11", "COTRN02C");  // Add transaction
        map.put("PF12", "CORPT00C");  // Reports
        PF_KEY_PROGRAM_MAP = Collections.unmodifiableMap(map);
    }

    /**
     * Get the program name for a given PF key.
     * @param pfKey e.g. "PF3", "PF7"
     * @return program name or empty string if not mapped
     */
    public static String getProgramForPfKey(String pfKey) {
        return PF_KEY_PROGRAM_MAP.getOrDefault(pfKey != null ? pfKey.trim() : "", "");
    }

    /**
     * Check if a PF key is a scroll key (PF7/PF8).
     */
    public static boolean isScrollKey(String pfKey) {
        String key = pfKey != null ? pfKey.trim() : "";
        return "PF7".equals(key) || "PF8".equals(key);
    }
}
