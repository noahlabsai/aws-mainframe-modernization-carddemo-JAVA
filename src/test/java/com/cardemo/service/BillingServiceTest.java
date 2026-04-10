package com.cardemo.service;

import com.cardemo.model.AccountRecord;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.TransactionRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock TransactionRepository transactionRepository;
    @InjectMocks BillingService billingService;

    @Test void testProcessPayment() {
        AccountRecord acct = new AccountRecord();
        acct.setAcctId(1L);
        acct.setCurrBal(new BigDecimal("500.00"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acct));
        when(accountRepository.save(any())).thenReturn(acct);
        assertDoesNotThrow(() -> billingService.processPayment(1L, new BigDecimal("100.00")));
        verify(accountRepository).save(any());
    }

    @Test void testProcessPaymentAccountNotFound() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> billingService.processPayment(999L, new BigDecimal("100.00")));
    }

    @Test void testGenerateStatement() {
        AccountRecord acct = new AccountRecord();
        acct.setAcctId(1L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acct));
        when(transactionRepository.findByTranCardNum(anyLong())).thenReturn(List.of());
        assertDoesNotThrow(() -> billingService.generateStatement(1L));
    }
}
