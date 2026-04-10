package com.cardemo.online;

import com.cardemo.model.AccountRecord;
import com.cardemo.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller translating COACTUPC.cbl and COACTVWC.cbl CICS screens.
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{acctId}")
    public ResponseEntity<AccountRecord> getAccount(@PathVariable long acctId) {
        return accountService.findById(acctId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<AccountRecord>> listAccounts() {
        return ResponseEntity.ok(accountService.findAll());
    }

    @GetMapping("/browse")
    public ResponseEntity<Page<AccountRecord>> browseAccounts(
            @RequestParam(defaultValue = "0") long startAcctId,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(accountService.browseAccounts(startAcctId, page));
    }

    @PostMapping
    public ResponseEntity<AccountRecord> createAccount(
            @Valid @RequestBody AccountRecord account) {
        return ResponseEntity.ok(accountService.createAccount(account));
    }

    @PutMapping("/{acctId}")
    public ResponseEntity<AccountRecord> updateAccount(
            @PathVariable long acctId,
            @Valid @RequestBody AccountRecord account) {
        account.setAcctId(acctId);
        return ResponseEntity.ok(accountService.updateAccount(account));
    }

    @DeleteMapping("/{acctId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable long acctId) {
        accountService.deleteAccount(acctId);
        return ResponseEntity.noContent().build();
    }
}
