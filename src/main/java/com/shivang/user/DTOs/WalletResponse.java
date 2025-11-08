package com.shivang.user.DTOs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
@AllArgsConstructor
public class WalletResponse {
    private String id, currency;
    private Timestamp last_updated;
    private Double current_balance;
}
