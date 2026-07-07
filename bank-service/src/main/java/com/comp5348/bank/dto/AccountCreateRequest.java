package com.comp5348.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreateRequest {
    private String accountNumber;
    private String accountHolder;
    private BigDecimal initialBalance;
}
