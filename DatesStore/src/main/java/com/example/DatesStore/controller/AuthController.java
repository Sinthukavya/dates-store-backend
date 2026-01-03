package com.example.DatesStore.controller;

import com.example.DatesStore.entity.Customer;
import com.example.DatesStore.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomerService customerService;

    public AuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/register")
    public Customer register(@RequestBody Customer c) {
        return customerService.register(c);
    }

    @PostMapping("/login")
    public Customer login(@RequestBody LoginRequest req) {
        Customer u = customerService.login(req.getEmail(), req.getPassword());
        if (u == null) throw new RuntimeException("Invalid credentials");
        return u;
    }

    public static class LoginRequest {
        private String email;
        private String password;

        // getters setters
        public String getEmail() {
            return email;
        }

        public void setEmail(String e) {
            this.email = e;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String p) {
            this.password = p;
        }
    }
}
