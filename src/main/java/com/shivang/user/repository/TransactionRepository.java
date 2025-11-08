package com.shivang.user.repository;

import com.shivang.user.DTOs.TransactionResponse;
import com.shivang.user.enums.TransactionEnum;
import com.shivang.user.enums.TransactionStatus;
import com.shivang.user.model.Transactions;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transactions, UUID> {
    @Query("""
            Select t from Transactions t where t.user.userId = :uid 
                AND (:start IS NULL OR :end IS NULL OR t.created_at BETWEEN :start AND :end) 
                AND (:status IS NULL OR t.status = :status) 
                AND (:type IS NULL OR t.txnType = :type)
            """)
    Page<Transactions> getByUserId(@Param("uid")UUID uid,
                                   @Param("start")Timestamp start,
                                   @Param("end")Timestamp end,
                                   @Param("status")TransactionStatus status,
                                   @Param("type")TransactionEnum type, Pageable pageInfo);
}
