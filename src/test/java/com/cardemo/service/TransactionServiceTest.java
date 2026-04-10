package com.cardemo.service;

import com.cardemo.model.TransactionRecord;
import com.cardemo.repository.*;;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock TransactionRepository transactionRepository;
    @Mock TranCatBalRepository tranCatBalRepository;
    @Mock TranTypeRepository tranTypeRepository;
    @Mock TranCatRepository tranCatRepository;
    @Mock AccountService accountService;
    @Mock CardXrefRepository cardXrefRepository;
    @InjectMocks TransactionService transactionService;

    @Test void testFindByCardNum() {
        TransactionRecord t = new TransactionRecord();
        t.setTranCardNum("4111111111111111");
        t.setTranAmt(new BigDecimal("50.00"));
        when(transactionRepository.findByCardNumOrdered("4111111111111111")).thenReturn(List.of(t));
        List<TransactionRecord> result = transactionService.findByCardNum("4111111111111111");
        assertEquals(1, result.size());
        assertEquals(new BigDecimal("50.00"), result.get(0).getTranAmt());
    }

    @Test void testFindByCardNumEmpty() {
        when(transactionRepository.findByCardNumOrdered("0")).thenReturn(List.of());
        assertTrue(transactionService.findByCardNum("0").isEmpty());
    }

    @Test void testSave() {
        TransactionRecord t = new TransactionRecord();
        when(transactionRepository.save(t)).thenReturn(t);
        assertNotNull(transactionService.save(t));
        verify(transactionRepository).save(t);
    }
}
