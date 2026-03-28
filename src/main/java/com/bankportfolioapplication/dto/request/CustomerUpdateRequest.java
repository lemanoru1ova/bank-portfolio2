package com.bankportfolioapplication.dto.request;

import lombok.Data;

@Data
public class CustomerUpdateRequest {
    private String fullName;
    private String phone;
}