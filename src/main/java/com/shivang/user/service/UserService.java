package com.shivang.user.service;

import com.shivang.user.DTOs.*;
import com.shivang.user.model.Transactions;
import com.shivang.user.model.UserModel;
import com.shivang.user.model.Wallet;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

public interface UserService {
    UserModel createUser(UserCreateDTO user);
    UserModel getUserDetails(String id);
    UserModel updateProfile(String id, UserCreateDTO request);
    SuccessMessage deleteAccount(String id);

    WalletResponse getMyWallet(String userId);
    WalletResponse deposit(DepositDTO request);
    WalletResponse withdraw(DepositDTO request);

    MyTransactionResponse getMyTransactions(TransactionConstraints constraints);

    PreferenceResponse updateMyPreference(PreferencesDTO request);
    PreferenceResponse getMyPreferences(String uid);
    PreferenceResponse setToDefault(String preference_id);
}
