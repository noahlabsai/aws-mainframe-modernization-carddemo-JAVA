package com.cardemo.service;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.CardRecord;
import com.cardemo.model.CardXrefRecord;
import com.cardemo.repository.CardRepository;
import com.cardemo.repository.CardXrefRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Translates COCRDLIC.cbl (Card List), COCRDSLC.cbl (Card Search),
 * COCRDUPC.cbl (Card Update) logic.
 */
@Service
@Transactional
public class CardService {

    private static final Logger log = LoggerFactory.getLogger(CardService.class);
    private static final int PAGE_SIZE = 10;

    private final CardRepository cardRepository;
    private final CardXrefRepository cardXrefRepository;

    public CardService(CardRepository cardRepository,
                       CardXrefRepository cardXrefRepository) {
        this.cardRepository = cardRepository;
        this.cardXrefRepository = cardXrefRepository;
    }

    public Optional<CardRecord> findByCardNum(String cardNum) {
        return cardRepository.findById(cardNum);
    }

    public List<CardRecord> findByAcctId(long acctId) {
        return cardRepository.findByCardAcctId(acctId);
    }

    public Page<CardRecord> browseCardsByAcct(long acctId, int page) {
        return cardRepository.findByCardAcctId(acctId, PageRequest.of(page, PAGE_SIZE));
    }

    public CardRecord createCard(CardRecord card) {
        if (cardRepository.existsById(card.getCardNum())) {
            throw new CardDemoException("DUPL", "CARDSERV",
                    "Card already exists: " + card.getCardNum());
        }
        log.info("Creating card: {}", card.getCardNum());
        return cardRepository.save(card);
    }

    public CardRecord updateCard(CardRecord card) {
        if (!cardRepository.existsById(card.getCardNum())) {
            throw new CardDemoException("NFND", "CARDSERV",
                    "Card not found: " + card.getCardNum());
        }
        log.info("Updating card: {}", card.getCardNum());
        return cardRepository.save(card);
    }

    public void deleteCard(String cardNum) {
        if (!cardRepository.existsById(cardNum)) {
            throw new CardDemoException("NFND", "CARDSERV",
                    "Card not found for delete: " + cardNum);
        }
        log.info("Deleting card: {}", cardNum);
        cardRepository.deleteById(cardNum);
    }

    /** Cross-reference lookup - replaces XREFFILE READ */
    public Optional<CardXrefRecord> findXrefByCardNum(String cardNum) {
        return cardXrefRepository.findById(cardNum);
    }

    public List<CardXrefRecord> findXrefByCustId(long custId) {
        return cardXrefRepository.findByXrefCustId(custId);
    }

    public List<CardXrefRecord> findXrefByAcctId(long acctId) {
        return cardXrefRepository.findByXrefAcctId(acctId);
    }

    public CardXrefRecord saveXref(CardXrefRecord xref) {
        return cardXrefRepository.save(xref);
    }
}
