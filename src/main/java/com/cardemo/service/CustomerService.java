package com.cardemo.service;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.CustomerRecord;
import com.cardemo.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Translates CBCUS01C.cbl (batch customer read) and online customer logic.
 */
@Service
@Transactional
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private static final int PAGE_SIZE = 7;

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Optional<CustomerRecord> findById(long custId) {
        return customerRepository.findById(custId);
    }

    public Page<CustomerRecord> browseCustomers(long startCustId, int page) {
        return customerRepository.findByCustIdGreaterThanEqual(
                startCustId, PageRequest.of(page, PAGE_SIZE));
    }

    public CustomerRecord createCustomer(CustomerRecord customer) {
        if (customerRepository.existsById(customer.getCustId())) {
            throw new CardDemoException("DUPL", "CUSTSERV",
                    "Customer already exists: " + customer.getCustId());
        }
        log.info("Creating customer: {}", customer.getCustId());
        return customerRepository.save(customer);
    }

    public CustomerRecord updateCustomer(CustomerRecord customer) {
        if (!customerRepository.existsById(customer.getCustId())) {
            throw new CardDemoException("NFND", "CUSTSERV",
                    "Customer not found: " + customer.getCustId());
        }
        log.info("Updating customer: {}", customer.getCustId());
        return customerRepository.save(customer);
    }

    public void deleteCustomer(long custId) {
        if (!customerRepository.existsById(custId)) {
            throw new CardDemoException("NFND", "CUSTSERV",
                    "Customer not found for delete: " + custId);
        }
        log.info("Deleting customer: {}", custId);
        customerRepository.deleteById(custId);
    }

    public List<CustomerRecord> searchByLastName(String lastName) {
        return customerRepository.findByCustLastNameContainingIgnoreCase(lastName);
    }

    public List<CustomerRecord> findAll() {
        return customerRepository.findAll();
    }
}
