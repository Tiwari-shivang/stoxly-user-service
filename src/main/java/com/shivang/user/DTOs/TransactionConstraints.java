package com.shivang.user.DTOs;

import com.shivang.user.enums.TransactionEnum;
import com.shivang.user.enums.TransactionStatus;
import lombok.*;

import java.sql.Timestamp;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
public class TransactionConstraints {
    private UUID uid;
    private Number limit, page;
    private Timestamp start, end;
    private TransactionStatus status;
    @Builder.Default
    private String dateSort = "desc";
    private String amountSort;
    private TransactionEnum type;
}
