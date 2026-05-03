package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Customer;
import com.vaadintest.cardflow.model.CustomerStatus;
import com.vaadintest.cardflow.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CustomerServiceTests {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void cleanDatabase() {
        customerRepository.deleteAll();
    }

    @Test
    void createsCustomerWithDefaultStatusAndCreationDate() {
        Customer customer = customerService.createCustomer("Amine", "Ziani", "amine@example.com", "0601020304");

        assertThat(customer.getFullName()).isEqualTo("Amine Ziani");
        assertThat(customer.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
        assertThat(customer.getCreatedAt()).isEqualTo(LocalDate.now());
    }

    @Test
    void searchesCustomerByEmail() {
        customerService.createCustomer("Amine", "Ziani", "amine@example.com", "0601020304");
        customerService.createCustomer("Sarah", "Bernard", "sarah@example.com", "0605060708");

        assertThat(customerService.search("amine@example.com"))
                .extracting(Customer::getFirstName)
                .containsExactly("Amine");
    }

    @Test
    void updatesCustomerInformationAndStatus() {
        Customer customer = customerService.createCustomer("Amine", "Ziani", "amine@example.com", "0601020304");

        Customer updated = customerService.updateCustomer(customer.getId(), "Amine", "Ziani", "new@example.com", "0611111111", CustomerStatus.WATCHLIST);

        assertThat(updated.getEmail()).isEqualTo("new@example.com");
        assertThat(updated.getPhone()).isEqualTo("0611111111");
        assertThat(updated.getStatus()).isEqualTo(CustomerStatus.WATCHLIST);
    }

    @Test
    void deletesCustomer() {
        Customer customer = customerService.createCustomer("Amine", "Ziani", "amine@example.com", "0601020304");

        customerService.deleteCustomer(customer.getId());

        assertThat(customerRepository.findAll()).isEmpty();
    }
}
