package com.cardemo.service;

import com.cardemo.model.AccountRecord;
import com.cardemo.repository.AccountRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterestCalcServiceTest {

    @Mock AccountRepository accountRepository;
    @InjectMocks InterestCalcService interestCalcService;

    @Test void testInstantiation() {
        assertNotNull(interestCalcService);
    }

    @Test void testCalculateInterest() {
        AccountRecord acct = new AccountRecord();
        acct.setAcctId(1L);
        acct.setCurrBal(new BigDecimal("1000.00"));
        acct.setCreditLimit(new BigDecimal("5000.00"));
        when(accountRepository.findAll()).thenReturn(List.of(acct));
        assertDoesNotThrow(() -> interestCalcService.calculateInterest());
    }

    @Test void testCalculateInterestEmptyAccounts() {
        when(accountRepository.findAll()).thenReturn(List.of());
        assertDoesNotThrow(() -> interestCalcService.calculateInterest());
    }
}
