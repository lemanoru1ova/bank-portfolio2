package com.bankportfolioapplication.service;

import com.bankportfolioapplication.dto.request.CustomerUpdateRequest;
import com.bankportfolioapplication.dto.response.CustomerResponse;
import com.bankportfolioapplication.entity.User;
import com.bankportfolioapplication.exception.ResourceNotFoundException;
import com.bankportfolioapplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepository userRepository;

    public CustomerResponse getCurrentCustomer() {
        String email = getCurrentEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("İstifadəçi tapılmadı"));

        CustomerResponse dto = new CustomerResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhone(user.getPhone());
        return dto;
    }

    @Transactional
    public CustomerResponse updateCurrentCustomer(CustomerUpdateRequest req) {
        String email = getCurrentEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("İstifadəçi tapılmadı"));

        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());

        userRepository.save(user);
        return getCurrentCustomer();
    }

    private String getCurrentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}