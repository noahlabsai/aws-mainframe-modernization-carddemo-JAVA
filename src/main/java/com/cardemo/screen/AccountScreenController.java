package com.cardemo.screen;

import com.cardemo.cpy.COCOM01Y;
import com.cardemo.model.AccountRecord;
import com.cardemo.service.AccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Screen controller for COACTVWC.cbl — Account View screen.
 *
 * COBOL flow:
 *   1. RECEIVE MAP('COACTV1A') — read account ID
 *   2. READ ACCTDAT — fetch account record
 *   3. SEND MAP('COACTV1A') — display account details
 */
@Controller
@RequestMapping("/screen")
public class AccountScreenController {

    private final AccountService accountService;
    private final ScreenRenderer renderer;
    private final SessionCommArea session;

    public AccountScreenController(AccountService accountService,
                                    ScreenRenderer renderer,
                                    SessionCommArea session) {
        this.accountService = accountService;
        this.renderer = renderer;
        this.session = session;
    }

    /** SEND MAP — display account view form. */
    @GetMapping("/account-view")
    public String showAccountView(Model model) {
        renderer.populateHeader(model, "CA00", "COACTVWC");
        renderer.setCursor(model, "acctId");

        // Pre-fill from COMMAREA if available
        COCOM01Y ca = session.getCommarea();
        if (ca.getCdemoCu00AcctId() > 0) {
            model.addAttribute("acctId", String.valueOf(ca.getCdemoCu00AcctId()));
        }
        return "coactvw";
    }

    /** RECEIVE MAP + READ ACCTDAT + SEND MAP with data. */
    @PostMapping("/account-view")
    public String viewAccount(
            @RequestParam String acctId,
            @RequestParam(defaultValue = "ENTER") String aidKey,
            Model model) {

        session.setEibaid(aidKey);

        if ("PF3".equalsIgnoreCase(aidKey)) {
            return "redirect:/screen/main-menu";
        }

        renderer.populateHeader(model, "CA00", "COACTVWC");

        try {
            long id = Long.parseLong(acctId.trim());
            Optional<AccountRecord> opt = accountService.findById(id);

            if (opt.isPresent()) {
                AccountRecord acct = opt.get();
                model.addAttribute("acctId", String.valueOf(acct.getAcctId()));
                model.addAttribute("acctStatus", acct.getAcctActiveStatus());
                model.addAttribute("acctCurrBal", acct.getAcctCurrBal().toPlainString());
                model.addAttribute("acctCreditLimit", acct.getAcctCreditLimit().toPlainString());
                model.addAttribute("acctCashCreditLimit", acct.getAcctCashCreditLimit().toPlainString());
                model.addAttribute("acctOpenDate", acct.getAcctOpenDate());
                model.addAttribute("acctExpDate", acct.getAcctExpiraionDate());
                model.addAttribute("acctGroupId", acct.getAcctGroupId());

                // Store in COMMAREA for downstream programs
                session.getCommarea().setCdemoCu00AcctId(acct.getAcctId());
                renderer.setInfo(model, "Account found.");
            } else {
                renderer.setError(model, "Account ID not found.");
                renderer.setCursor(model, "acctId");
            }
            model.addAttribute("acctIdInput", acctId);
        } catch (NumberFormatException e) {
            renderer.setError(model, "Invalid Account ID. Enter numeric value.");
            renderer.setCursor(model, "acctId");
        }

        return "coactvw";
    }
}
