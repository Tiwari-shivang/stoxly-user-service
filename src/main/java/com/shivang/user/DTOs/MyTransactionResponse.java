package com.shivang.user.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class MyTransactionResponse {
    private int totalPages;
    private Long totalRecords;
    private int currentPage;
    private List<TransactionResponse> transactions;
}
