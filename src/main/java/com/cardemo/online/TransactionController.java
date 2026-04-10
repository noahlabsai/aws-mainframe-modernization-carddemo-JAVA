package com.cardemo.online;

import com.cardemo.model.TransactionRecord;
import com.cardemo.model.TranTypeRecord;
import com.cardemo.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller translating COTRN00C/01C/02C CICS screens.
 */
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/{tranId}")
    public ResponseEntity<TransactionRecord> getTransaction(
            @PathVariable String tranId) {
        return transactionService.findById(tranId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-card/{cardNum}")
    public ResponseEntity<List<TransactionRecord>> getByCard(
            @PathVariable String cardNum) {
        return ResponseEntity.ok(transactionService.findByCardNum(cardNum));
    }

    @GetMapping("/browse/{cardNum}")
    public ResponseEntity<Page<TransactionRecord>> browseByCard(
            @PathVariable String cardNum,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(
                transactionService.browseByCardNum(cardNum, page));
    }

    @PostMapping
    public ResponseEntity<TransactionRecord> postTransaction(
            @Valid @RequestBody TransactionRecord tran) {
        return ResponseEntity.ok(transactionService.postTransaction(tran));
    }

    @GetMapping("/types")
    public ResponseEntity<List<TranTypeRecord>> getTranTypes() {
        return ResponseEntity.ok(transactionService.getAllTranTypes());
    }
}
