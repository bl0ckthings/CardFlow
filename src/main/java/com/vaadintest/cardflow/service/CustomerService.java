package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Customer;
import com.vaadintest.cardflow.model.CustomerStatus;
import com.vaadintest.cardflow.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Not Found"));
    }

    public List<Customer> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String criteria = query.trim();
        return customerRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                criteria,
                criteria,
                criteria,
                criteria
        );
    }

    public Customer createCustomer(String firstName, String lastName, String email, String phone) {
        Customer customer = Customer.builder()
                .firstName(requireText(firstName, "First name is required"))
                .lastName(requireText(lastName, "Last name is required"))
                .email(requireText(email, "Email is required"))
                .phone(phone == null ? "" : phone.trim())
                .status(CustomerStatus.ACTIVE)
                .build();
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, String firstName, String lastName, String email, String phone, CustomerStatus status) {
        Customer customer = findById(id);
        customer.setFirstName(requireText(firstName, "First name is required"));
        customer.setLastName(requireText(lastName, "Last name is required"));
        customer.setEmail(requireText(email, "Email is required"));
        customer.setPhone(phone == null ? "" : phone.trim());
        customer.setStatus(status == null ? CustomerStatus.ACTIVE : status);
        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = findById(id);
        customerRepository.delete(customer);
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
