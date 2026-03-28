package com.bankportfolioapplication.dto.response;

import com.bankportfolioapplication.enums.AccountStatus;
import com.bankportfolioapplication.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountResponse {
    private Long id;
    private String iban;
    private Currency currency;
    private BigDecimal balance;
    private AccountStatus status;
}