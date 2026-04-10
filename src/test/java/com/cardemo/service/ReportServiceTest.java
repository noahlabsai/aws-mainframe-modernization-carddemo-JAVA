package com.cardemo.service;

import com.cardemo.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock TransactionRepository transactionRepository;
    @InjectMocks ReportService reportService;

    @Test void testInstantiation() {
        assertNotNull(reportService);
    }

    @Test void testGenerateTransactionReport() {
        when(transactionRepository.findAll()).thenReturn(List.of());
        assertDoesNotThrow(() -> reportService.generateTransactionReport());
    }
}
