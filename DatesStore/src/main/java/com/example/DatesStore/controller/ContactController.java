package com.example.DatesStore.controller;

import com.example.DatesStore.entity.ContactMessage;
import com.example.DatesStore.service.ContactMessageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = "http://localhost:3000")
public class ContactController {

    private final ContactMessageService service;

    public ContactController(ContactMessageService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> submitContactForm(
            @RequestBody ContactMessage message) {

        service.saveMessage(message);
        return ResponseEntity.ok("Message sent successfully");
    }
}
