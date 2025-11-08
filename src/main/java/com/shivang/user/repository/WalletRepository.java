package com.shivang.user.repository;

import com.shivang.user.model.UserModel;
import com.shivang.user.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Wallet findByUser_UserId(UUID user);
}
