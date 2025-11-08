package com.shivang.user.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepositDTO {
    private String wallet_id;
    private Double amount;
}
