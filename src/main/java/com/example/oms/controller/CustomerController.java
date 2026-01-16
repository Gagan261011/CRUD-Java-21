package com.example.oms.controller;

import com.example.oms.dto.CreateCustomerRequest;
import com.example.oms.dto.UpdateAddressRequest;
import com.example.oms.entity.Customer;
import com.example.oms.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "REST APIs for Customer")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new customer")
    public Customer createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setCountry(request.getCountry());
        return customerService.createCustomer(customer);
    }

    @PutMapping("/{id}/address")
    @Operation(summary = "Update customer address")
    public Customer updateAddress(@PathVariable Long id, @Valid @RequestBody UpdateAddressRequest request) {
        return customerService.updateCustomerAddress(id, request.getAddress(), request.getCity(), request.getCountry());
    }
}
