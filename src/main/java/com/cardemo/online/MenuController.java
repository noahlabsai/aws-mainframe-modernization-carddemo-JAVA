package com.cardemo.online;

import com.cardemo.service.MenuService;
import com.cardemo.service.MenuService.MenuOption;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller translating COMEN01C/COADM01C menu screens.
 */
@RestController
@RequestMapping("/api/v1/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, MenuOption>> getUserMenu() {
        return ResponseEntity.ok(menuService.getUserMenu());
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, MenuOption>> getAdminMenu() {
        return ResponseEntity.ok(menuService.getAdminMenu());
    }

    @PostMapping("/navigate")
    public ResponseEntity<Map<String, String>> navigate(
            @RequestParam String selection,
            @RequestParam String userType) {
        String program = menuService.resolveProgram(selection, userType);
        if (program.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid selection"));
        }
        return ResponseEntity.ok(Map.of("program", program));
    }
}
