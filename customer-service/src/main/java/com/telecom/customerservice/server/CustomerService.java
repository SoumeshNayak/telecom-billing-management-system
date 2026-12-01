package com.telecom.customerservice.server;

import com.telecom.customerservice.entity.Customer;
import com.telecom.customerservice.exception.CustomerNotFoundException;
import com.telecom.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;import com.telecom.customerservice.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private static final Logger log =
            LoggerFactory.getLogger(CustomerService.class);


    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    public Customer createCustomer(Customer customer) {
        log.info("Creating a new customer");
        Customer savedCustomer = customerRepository.save(customer);

        log.info("Customer created successfully. Customer ID: {}",
                savedCustomer.getId());

        return savedCustomer;
    }

    public List<Customer> getAllCustomers() {
        log.debug("Fetching all customers");
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        log.debug("Fetching customer with ID: {}", id);
        return customerRepository.findById(id)
                .orElseThrow(() ->{
                    log.warn("Customer not found. Customer ID: {}", id);
                    return new CustomerNotFoundException("Customer not found with id "+id);
                });

    }
}
