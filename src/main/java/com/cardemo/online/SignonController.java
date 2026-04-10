package com.cardemo.online;

import com.cardemo.service.SignonService;
import com.cardemo.service.SignonService.SignonResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller translating COSGN00C.cbl CICS screen interactions.
 */
@RestController
@RequestMapping("/api/v1/signon")
public class SignonController {

    private final SignonService signonService;

    public SignonController(SignonService signonService) {
        this.signonService = signonService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> signOn(
            @RequestParam @NotBlank @Size(max = 8) String userId,
            @RequestParam @NotBlank @Size(max = 8) String password) {

        SignonResult result = signonService.processSignOn(userId, password);

        if (result.isSuccess()) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "nextProgram", result.getNextProgram(),
                    "userId", result.getCommArea().getCdemoUserId(),
                    "userType", result.getCommArea().getCdemoUserType()
            ));
        } else {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", result.getMessage()
            ));
        }
    }
}
