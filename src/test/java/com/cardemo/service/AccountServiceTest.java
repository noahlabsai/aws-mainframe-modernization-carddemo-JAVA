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
class AccountServiceTest {

    @Mock AccountRepository accountRepository;
    @InjectMocks AccountService accountService;

    @Test void testFindById() {
        AccountRecord acct = new AccountRecord();
        acct.setAcctId(1L);
        acct.setCurrBal(new BigDecimal("1000.00"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acct));
        Optional<AccountRecord> result = accountService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getAcctId());
    }

    @Test void testFindByIdNotFound() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());
        Optional<AccountRecord> result = accountService.findById(999L);
        assertFalse(result.isPresent());
    }

    @Test void testSave() {
        AccountRecord acct = new AccountRecord();
        acct.setAcctId(2L);
        when(accountRepository.save(acct)).thenReturn(acct);
        AccountRecord saved = accountService.save(acct);
        assertEquals(2L, saved.getAcctId());
        verify(accountRepository).save(acct);
    }

    @Test void testFindAll() {
        when(accountRepository.findAll()).thenReturn(List.of(new AccountRecord(), new AccountRecord()));
        List<AccountRecord> all = accountService.findAll();
        assertEquals(2, all.size());
    }
}
