package com.cardemo.service;

import com.cardemo.model.CardRecord;
import com.cardemo.repository.CardRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock CardRepository cardRepository;
    @InjectMocks CardService cardService;

    @Test void testFindByCardNum() {
        CardRecord card = new CardRecord();
        card.setCardNum(4111111111111111L);
        card.setCardAcctId(100L);
        when(cardRepository.findById(4111111111111111L)).thenReturn(Optional.of(card));
        Optional<CardRecord> result = cardService.findByCardNum(4111111111111111L);
        assertTrue(result.isPresent());
        assertEquals(100L, result.get().getCardAcctId());
    }

    @Test void testFindByCardNumNotFound() {
        when(cardRepository.findById(0L)).thenReturn(Optional.empty());
        Optional<CardRecord> result = cardService.findByCardNum(0L);
        assertFalse(result.isPresent());
    }

    @Test void testFindByAccountId() {
        CardRecord c1 = new CardRecord();
        c1.setCardAcctId(100L);
        CardRecord c2 = new CardRecord();
        c2.setCardAcctId(100L);
        when(cardRepository.findByCardAcctId(100L)).thenReturn(List.of(c1, c2));
        List<CardRecord> cards = cardService.findByAccountId(100L);
        assertEquals(2, cards.size());
    }

    @Test void testSave() {
        CardRecord card = new CardRecord();
        when(cardRepository.save(card)).thenReturn(card);
        CardRecord saved = cardService.save(card);
        assertNotNull(saved);
        verify(cardRepository).save(card);
    }
}
