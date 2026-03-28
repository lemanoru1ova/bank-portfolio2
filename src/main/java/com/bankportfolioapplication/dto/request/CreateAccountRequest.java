package com.bankportfolioapplication.dto.request;

import com.bankportfolioapplication.enums.Currency;
import lombok.Data;

@Data
public class CreateAccountRequest {
    private Currency currency;
}