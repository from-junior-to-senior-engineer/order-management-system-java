package com.legacy.ordermanagement.service;

import com.legacy.ordermanagement.dto.request.CustomerRequest;
import com.legacy.ordermanagement.dto.response.CustomerResponse;
import com.legacy.ordermanagement.entity.Customer;
import com.legacy.ordermanagement.exception.CustomerNotFoundException;
import com.legacy.ordermanagement.mapper.CustomerMapper;
import com.legacy.ordermanagement.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing customers.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Returns all customers in the system.
     */
    @Transactional
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerMapper::toResponse)
                .toList();
    }

    /**
     * Finds a customer by ID. Throws CustomerNotFoundException if not found.
     */
    public Customer getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id).orElse(null);
        if (customer == null) {
            throw new CustomerNotFoundException(id);
        }
        return customer;
    }

    /**
     * Creates a new customer from the given request.
     */
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setEmail(request.email());
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toResponse(saved);
    }

    /**
     * Updates an existing customer with data from the request.
     */
    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = getCustomerById(id);
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        Customer updated = customerRepository.save(customer);
        return CustomerMapper.toResponse(updated);
    }

    /**
     * Deletes a customer by ID.
     */
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }
}
