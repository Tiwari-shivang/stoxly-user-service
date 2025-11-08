package com.shivang.user.DTOs;

import com.shivang.user.enums.TransactionEnum;
import com.shivang.user.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


import java.sql.Timestamp;

@Getter
@Setter
@AllArgsConstructor
public class TransactionResponse {
    private String txn_id;
    private TransactionEnum txn_type;
    private Double amount;
    private TransactionStatus status;
    private String description;
    private Timestamp txn_time;
}
