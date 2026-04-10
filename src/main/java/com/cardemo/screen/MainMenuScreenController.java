package com.cardemo.screen;

import com.cardemo.cpy.COCOM01Y;
import com.cardemo.cpy.COMEN02Y;
import com.cardemo.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Screen controller for COMEN01C.cbl — Main Menu screen.
 *
 * COBOL flow:
 *   1. BUILD-MENU-OPTIONS from COMEN02Y copybook
 *   2. SEND MAP('COMEN1A') — display menu
 *   3. RECEIVE MAP — read option selection
 *   4. INQUIRE PROGRAM — check if target program installed
 *   5. XCTL to selected program
 */
@Controller
@RequestMapping("/screen")
public class MainMenuScreenController {

    private final MenuService menuService;
    private final ScreenRenderer renderer;
    private final SessionCommArea session;

    public MainMenuScreenController(MenuService menuService,
                                     ScreenRenderer renderer,
                                     SessionCommArea session) {
        this.menuService = menuService;
        this.renderer = renderer;
        this.session = session;
    }

    /**
     * SEND MAP('COMEN1A') — display main menu.
     * COBOL: 9000-SEND-MENU paragraph
     */
    @GetMapping("/main-menu")
    public String showMainMenu(Model model) {
        renderer.populateHeader(model, "CM00", "COMEN01C");

        // BUILD-MENU-OPTIONS: populate from COMEN02Y copybook
        COMEN02Y.MenuOption[] options = COMEN02Y.MENU_OPTIONS;
        for (int i = 0; i < options.length && i < 12; i++) {
            COMEN02Y.MenuOption opt = options[i];
            if (opt != null && !opt.optionText().isEmpty()) {
                model.addAttribute("optn" + String.format("%03d", i + 1),
                        String.format("%2d. %s", i + 1, opt.optionText()));
            }
        }

        renderer.setCursor(model, "option");
        return "comen01";
    }

    /**
     * RECEIVE MAP + option processing.
     * COBOL: 1000-PROCESS-INPUTS → INQUIRE PROGRAM → XCTL
     */
    @PostMapping("/main-menu")
    public String processMenuSelection(
            @RequestParam String option,
            @RequestParam(defaultValue = "ENTER") String aidKey,
            Model model) {

        session.setEibaid(aidKey);

        if ("PF3".equalsIgnoreCase(aidKey)) {
            return "redirect:/screen/signon";
        }

        try {
            int optNum = Integer.parseInt(option.trim());
            COMEN02Y.MenuOption[] options = COMEN02Y.MENU_OPTIONS;

            if (optNum < 1 || optNum > options.length || options[optNum - 1] == null
                    || options[optNum - 1].optionText().isEmpty()) {
                renderer.populateHeader(model, "CM00", "COMEN01C");
                renderer.setError(model, "Invalid option. Please try again.");
                return showMainMenu(model);
            }

            String targetProgram = options[optNum - 1].programName();
            COCOM01Y ca = session.getCommarea();
            ca.setCdemoFromTranid("CM00");
            ca.setCdemoFromProgram("COMEN01C");
            ca.setCdemoPgmContext(0);

            // Route to the appropriate screen
            return "redirect:/screen/" + resolveScreenPath(targetProgram);

        } catch (NumberFormatException e) {
            renderer.populateHeader(model, "CM00", "COMEN01C");
            renderer.setError(model, "Invalid option. Please enter a number.");
            return showMainMenu(model);
        }
    }

    /** Map COBOL program names to screen URL paths. */
    private String resolveScreenPath(String program) {
        return switch (program) {
            case "COACTVWC" -> "account-view";
            case "COACTUPC" -> "account-update";
            case "COCRDSLC" -> "card-view";
            case "COCRDUPC" -> "card-update";
            case "COCRDLIC" -> "card-list";
            case "COTRN00C" -> "transaction-list";
            case "COTRN01C" -> "transaction-view";
            case "COTRN02C" -> "transaction-add";
            case "CORPT00C" -> "report";
            case "COBIL00C" -> "bill-payment";
            case "COPAUS0C" -> "pending-auth";
            default -> "main-menu";
        };
    }
}
