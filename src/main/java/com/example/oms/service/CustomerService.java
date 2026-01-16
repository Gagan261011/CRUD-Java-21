package com.example.oms.service;

import com.example.oms.entity.Customer;
import com.example.oms.exception.ResourceNotFoundException;
import com.example.oms.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public Customer createCustomer(Customer customer) {
        log.info("Creating new customer: {}", customer.getEmail());
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        return customerRepository.save(customer);
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional
    public Customer updateCustomerAddress(Long id, String address, String city, String country) {
        log.info("Updating address for customer id: {}", id);
        Customer customer = getCustomerById(id);
        customer.setAddress(address);
        customer.setCity(city);
        customer.setCountry(country);
        return customerRepository.save(customer);
    }
}
