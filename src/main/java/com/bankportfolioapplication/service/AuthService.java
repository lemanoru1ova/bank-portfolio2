package com.bankportfolioapplication.service;

import com.bankportfolioapplication.dto.request.RegisterRequest;
import com.bankportfolioapplication.dto.request.LoginRequest;
import com.bankportfolioapplication.dto.response.LoginResponse;
import com.bankportfolioapplication.entity.Role;
import com.bankportfolioapplication.entity.User;
import com.bankportfolioapplication.exception.DuplicateEmailException;
import com.bankportfolioapplication.repository.RoleRepository;
import com.bankportfolioapplication.repository.UserRepository;
import com.bankportfolioapplication.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public String register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateEmailException("Bu email artıq qeydiyyatdan keçib: " + req.getEmail());
        }

        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("ROLE_USER tapılmadı"));

        user.setRoles(Set.of(userRole));
        userRepository.save(user);

        return "Qeydiyyat uğurla tamamlandı!";
    }

    public LoginResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(req.getEmail());
        String token = jwtService.generateToken(userDetails);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        return response;
    }
}