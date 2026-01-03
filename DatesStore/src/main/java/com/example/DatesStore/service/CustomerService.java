package com.example.DatesStore.service;

import com.example.DatesStore.entity.Customer;
import com.example.DatesStore.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerService {
    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo){ this.repo = repo; }

    public Customer register(Customer c) {
        // naive check: email unique
        Optional<Customer> exists = repo.findByEmail(c.getEmail());
        if (exists.isPresent()) {
            throw new RuntimeException("Email already registered");
        }
        return repo.save(c);
    }

    public Customer login(String email, String password) {
        return repo.findByEmail(email)
                .filter(u -> u.getPassword().equals(password))
                .orElse(null);
    }

    public Customer getById(Long id) {
        return repo.findById(id).orElse(null);
    }
}