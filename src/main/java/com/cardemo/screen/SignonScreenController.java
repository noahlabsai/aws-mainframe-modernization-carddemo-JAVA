package com.cardemo.screen;

import com.cardemo.cpy.COCOM01Y;
import com.cardemo.service.SignonService;
import com.cardemo.service.SignonService.SignonResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Screen controller for COSGN00C.cbl — Sign-On screen.
 *
 * COBOL flow:
 *   1. SEND MAP('COSGN0A') — display sign-on form
 *   2. RECEIVE MAP('COSGN0A') — read userid/password
 *   3. Validate against USRSEC file
 *   4. If admin → XCTL to COADM01C; if regular → XCTL to COMEN01C
 *
 * Java flow:
 *   GET  /screen/signon → render sign-on form (SEND MAP)
 *   POST /screen/signon → validate + redirect (RECEIVE MAP + XCTL)
 */
@Controller
@RequestMapping("/screen")
public class SignonScreenController {

    private final SignonService signonService;
    private final ScreenRenderer renderer;
    private final SessionCommArea session;

    public SignonScreenController(SignonService signonService,
                                  ScreenRenderer renderer,
                                  SessionCommArea session) {
        this.signonService = signonService;
        this.renderer = renderer;
        this.session = session;
    }

    /**
     * SEND MAP('COSGN0A') — display sign-on screen.
     * COBOL: 2000-SEND-SIGNON paragraph
     */
    @GetMapping("/signon")
    public String showSignonScreen(Model model) {
        session.reset();  // EIBCALEN = 0 on first entry
        renderer.populateHeader(model, "CS00", "COSGN00C");
        renderer.setCursor(model, "userid");
        return "cosgn00";
    }

    /**
     * RECEIVE MAP('COSGN0A') + validation + XCTL.
     * COBOL: 1000-PROCESS-INPUTS → 2500-VALIDATE-USERID → XCTL
     */
    @PostMapping("/signon")
    public String processSignOn(
            @RequestParam String userid,
            @RequestParam String password,
            @RequestParam(defaultValue = "ENTER") String aidKey,
            Model model) {

        // Simulate EIBAID check
        session.setEibaid(aidKey);

        if ("PF3".equalsIgnoreCase(aidKey)) {
            // COBOL: EXEC CICS SEND TEXT FROM(CCDA-MSG-THANK-YOU) RETURN
            model.addAttribute("message", "Thank you for using CardDemo. Goodbye.");
            return "goodbye";
        }

        // COBOL: MOVE FUNCTION UPPER-CASE(USERIDI) TO USERIDI
        String uid = userid.toUpperCase().trim();
        String pwd = password.trim();

        // Validate
        SignonResult result = signonService.processSignOn(uid, pwd);

        if (result.isSuccess()) {
            // Populate COMMAREA for next program
            COCOM01Y ca = session.getCommarea();
            ca.setCdemoUserId(uid);
            ca.setCdemoUserType(result.getCommArea().getCdemoUserType());
            session.returnTransid(
                    "A".equals(ca.getCdemoUserType()) ? "CA00" : "CM00");

            // XCTL to admin menu or main menu
            if ("A".equals(ca.getCdemoUserType())) {
                return "redirect:/screen/admin-menu";
            } else {
                return "redirect:/screen/main-menu";
            }
        } else {
            // COBOL: MOVE DFHRED TO ERRMSGC, MOVE error TO ERRMSGO
            renderer.populateHeader(model, "CS00", "COSGN00C");
            renderer.setError(model, result.getMessage());
            renderer.setCursor(model, "userid");
            model.addAttribute("userid", uid);
            return "cosgn00";
        }
    }
}
