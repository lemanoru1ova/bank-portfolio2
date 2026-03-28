package com.bankportfolioapplication.service;

import com.bankportfolioapplication.dto.request.CreateAccountRequest;
import com.bankportfolioapplication.dto.response.AccountResponse;
import com.bankportfolioapplication.entity.Account;
import com.bankportfolioapplication.entity.User;
import com.bankportfolioapplication.enums.AccountStatus;
import com.bankportfolioapplication.exception.AccessDeniedException;
import com.bankportfolioapplication.exception.ResourceNotFoundException;
import com.bankportfolioapplication.repository.AccountRepository;
import com.bankportfolioapplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountResponse createAccount(CreateAccountRequest req) {
        String email = getCurrentEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("İstifadəçi tapılmadı"));

        Account account = new Account();
        account.setIban(generateIban());
        account.setCurrency(req.getCurrency() != null ? req.getCurrency() : com.bankportfolioapplication.enums.Currency.AZN);
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        account.setUser(user);

        Account saved = accountRepository.save(account);
        return mapToResponse(saved);
    }

    public List<AccountResponse> getMyAccounts() {
        String email = getCurrentEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("İstifadəçi tapılmadı"));

        return accountRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AccountResponse getAccountById(Long id) {
        String email = getCurrentEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("İstifadəçi tapılmadı"));

        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equals(r.getName()));

        Account account;
        if (isAdmin) {
            account = accountRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Hesab tapılmadı"));
        } else {
            account = accountRepository.findByIdAndUserId(id, user.getId())
                    .orElseThrow(() -> new AccessDeniedException("Bu hesaba baxmaq üçün icazəniz yoxdur"));
        }

        return mapToResponse(account);
    }

    private AccountResponse mapToResponse(Account a) {
        AccountResponse r = new AccountResponse();
        r.setId(a.getId());
        r.setIban(a.getIban());
        r.setCurrency(a.getCurrency());
        r.setBalance(a.getBalance());
        r.setStatus(a.getStatus());
        return r;
    }

    private String getCurrentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private String generateIban() {
        return "AZ" + String.format("%02d", (int)(Math.random()*90+10)) +
                "BANK" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}