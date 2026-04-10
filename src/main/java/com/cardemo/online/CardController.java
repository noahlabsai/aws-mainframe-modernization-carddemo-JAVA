package com.cardemo.online;

import com.cardemo.model.CardRecord;
import com.cardemo.model.CardXrefRecord;
import com.cardemo.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller translating COCRDLIC/COCRDSLC/COCRDUPC CICS screens.
 */
@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/{cardNum}")
    public ResponseEntity<CardRecord> getCard(@PathVariable String cardNum) {
        return cardService.findByCardNum(cardNum)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-account/{acctId}")
    public ResponseEntity<List<CardRecord>> getCardsByAcct(
            @PathVariable long acctId) {
        return ResponseEntity.ok(cardService.findByAcctId(acctId));
    }

    @GetMapping("/browse/{acctId}")
    public ResponseEntity<Page<CardRecord>> browseCards(
            @PathVariable long acctId,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(cardService.browseCardsByAcct(acctId, page));
    }

    @PostMapping
    public ResponseEntity<CardRecord> createCard(
            @Valid @RequestBody CardRecord card) {
        return ResponseEntity.ok(cardService.createCard(card));
    }

    @PutMapping("/{cardNum}")
    public ResponseEntity<CardRecord> updateCard(
            @PathVariable String cardNum,
            @Valid @RequestBody CardRecord card) {
        card.setCardNum(cardNum);
        return ResponseEntity.ok(cardService.updateCard(card));
    }

    @DeleteMapping("/{cardNum}")
    public ResponseEntity<Void> deleteCard(@PathVariable String cardNum) {
        cardService.deleteCard(cardNum);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/xref/{cardNum}")
    public ResponseEntity<CardXrefRecord> getXref(
            @PathVariable String cardNum) {
        return cardService.findXrefByCardNum(cardNum)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
