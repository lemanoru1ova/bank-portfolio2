package com.bankportfolioapplication.controller;

import com.bankportfolioapplication.dto.request.CustomerUpdateRequest;
import com.bankportfolioapplication.dto.response.CustomerResponse;
import com.bankportfolioapplication.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMe() {
        return ResponseEntity.ok(customerService.getCurrentCustomer());
    }

    @PutMapping("/me")
    public ResponseEntity<CustomerResponse> updateMe(@Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(customerService.updateCurrentCustomer(request));
    }
}