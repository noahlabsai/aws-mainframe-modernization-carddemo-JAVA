package com.cardemo.service;

import com.cardemo.model.CustomerRecord;
import com.cardemo.repository.CustomerRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock CustomerRepository customerRepository;
    @InjectMocks CustomerService customerService;

    @Test void testFindById() {
        CustomerRecord cust = new CustomerRecord();
        cust.setCustId(1L);
        cust.setCustFirstName("JOHN");
        cust.setCustLastName("DOE");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(cust));
        Optional<CustomerRecord> result = customerService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals("JOHN", result.get().getCustFirstName());
    }

    @Test void testFindByIdNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());
        assertFalse(customerService.findById(999L).isPresent());
    }

    @Test void testSave() {
        CustomerRecord cust = new CustomerRecord();
        when(customerRepository.save(cust)).thenReturn(cust);
        assertNotNull(customerService.save(cust));
        verify(customerRepository).save(cust);
    }

    @Test void testFindAll() {
        when(customerRepository.findAll()).thenReturn(List.of(new CustomerRecord()));
        assertEquals(1, customerService.findAll().size());
    }
}
