package com.shivang.user.service.Impl;

import com.shivang.user.DTOs.*;
import com.shivang.user.enums.TransactionEnum;
import com.shivang.user.enums.TransactionStatus;
import com.shivang.user.model.*;
import com.shivang.user.repository.*;
import com.shivang.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserService_Impl implements UserService {
    @Autowired
    private UserRepository repo;

    @Autowired
    private PreferencesRepository prefRepo;

    @Autowired
    private WalletRepository walletRepo;

    @Autowired
    private LogsRepository logsRepo;

    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    @Transactional
    public UserModel createUser(UserCreateDTO request){
        UserModel user = new UserModel();
        user.setFull_name(request.getFull_name());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setGender(request.getGender());
        user.setDate_of_birth(request.getDate_of_birth());
        user = repo.save(user);

        // New log entry
        Logs newLog = new Logs();
        newLog.setUser(user);
        newLog.setAction("Register");
        newLog.setDetails("Account created with id: " + user.getUserId());
        logsRepo.save(newLog);

        // New preference
        Preferences newPref = new Preferences();
        newPref.setUser(user);
        newPref.setTheme("light");
        newPref.setCurrency_preference("INR");
        newPref.setNotificationEnabled(false);
        prefRepo.save(newPref);

        // New Wallet
        Wallet newWallet = new Wallet();
        newWallet.setUser(user);
        newWallet.setCurrentBalance(0.00);
        newWallet.setCurrency("INR");
        walletRepo.save(newWallet);

        return user;
    }

    @Override
    public UserModel getUserDetails(String id){
        Logs log = new Logs();
        UserModel user = repo.findById(UUID.fromString(id)).orElseThrow(() -> new RuntimeException("Not found"));
        createLogEntry(user, "Profile viewed", "User viewed the profile");
        return user;
    }

    @Override
    @Transactional
    public UserModel updateProfile(String id, UserCreateDTO request){
        UserModel currentProfile = repo.findById(UUID.fromString(id)).orElseThrow(() -> new RuntimeException("Not found"));
        currentProfile.setPhone(request.getPhone());
        currentProfile.setAddress(request.getAddress());
        currentProfile.setFull_name(request.getFull_name());
        currentProfile.setDate_of_birth(request.getDate_of_birth());
        repo.save(currentProfile);
        createLogEntry(currentProfile, "Profile updated", "User updated the profile");;
        return currentProfile;
    }

    @Override
    @Transactional
    public SuccessMessage deleteAccount(String id){
        UserModel user = repo.findById(UUID.fromString(id)).orElseThrow(() -> new RuntimeException("Not found"));
        repo.deleteById(UUID.fromString(id));
        createLogEntry(user, "Delete", "User deleted the profile");
        return new SuccessMessage("Account with user id: " + id + " Deleted successfully !");
    }

    @Override
    public WalletResponse getMyWallet(String userId){
        Wallet wallet = walletRepo.findByUser_UserId(UUID.fromString(userId));
        return new WalletResponse(wallet.getWalletId().toString(), wallet.getCurrency(), wallet.getLast_updated(), wallet.getCurrentBalance());
    }

    @Override
    @Transactional
    public WalletResponse deposit(DepositDTO request){
        Wallet myWallet = walletRepo.findById(UUID.fromString(request.getWallet_id())).orElseThrow(() -> new RuntimeException("Not found"));
        myWallet.setCurrentBalance(myWallet.getCurrentBalance() + request.getAmount());
        myWallet.setLast_updated(Timestamp.from(Instant.now()));
        myWallet = walletRepo.save(myWallet);
        Transactions transaction = new Transactions();
        transaction.setWallet(myWallet);
        transaction.setUser(myWallet.getUser());
        transaction.setTxnType(TransactionEnum.DEPOSIT);
        transaction.setAmount(request.getAmount());
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setDescription("User with id: " + myWallet.getUser().getUserId().toString() + " deposited amount: " + request.getAmount().toString());
        transactionRepository.save(transaction);
        return new WalletResponse(myWallet.getWalletId().toString(), myWallet.getCurrency(), myWallet.getLast_updated(), myWallet.getCurrentBalance());
    }

    @Override
    @Transactional
    public WalletResponse withdraw(DepositDTO request){
        Wallet myWallet = walletRepo.findById(UUID.fromString(request.getWallet_id())).orElseThrow(() -> new RuntimeException("Not found"));
        if(myWallet.getCurrentBalance() >= request.getAmount()){
            myWallet.setCurrentBalance(myWallet.getCurrentBalance() - request.getAmount());
            myWallet = walletRepo.save(myWallet);
            Transactions transaction = new Transactions();
            transaction.setWallet(myWallet);
            transaction.setUser(myWallet.getUser());
            transaction.setTxnType(TransactionEnum.WITHDRAWAL);
            transaction.setAmount(request.getAmount());
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setDescription("User with id: " + myWallet.getUser().getUserId().toString() + " withdraw amount: " + request.getAmount().toString());
            transactionRepository.save(transaction);
            return new WalletResponse(myWallet.getWalletId().toString(), myWallet.getCurrency(), myWallet.getLast_updated(), myWallet.getCurrentBalance());
        }
        return null;
    }

    @Override
    public MyTransactionResponse getMyTransactions(TransactionConstraints constraints){
        Sort sorting = Sort.by("created_at").descending();
        if(constraints.getAmountSort() != null){
            if(constraints.getDateSort().equalsIgnoreCase("asc")){
                if(constraints.getAmountSort().equalsIgnoreCase("asc")){
                    sorting = Sort.by(Sort.Order.asc("created_at"), Sort.Order.asc("amount"));
                }
                else{
                    sorting = Sort.by(Sort.Order.asc("created_at"), Sort.Order.desc("amount"));
                }
            }
            else{
                if(constraints.getAmountSort().equalsIgnoreCase("asc")){
                    sorting = Sort.by(Sort.Order.desc("created_at"), Sort.Order.asc("amount"));
                }
                else{
                    sorting = Sort.by(Sort.Order.desc("created_at"), Sort.Order.desc("amount"));
                }
            }
        }
        Pageable pageable = PageRequest.of(constraints.getPage().intValue(),constraints.getLimit().intValue(), sorting);
        List<Transactions> transactions = transactionRepository.getByUserId(constraints.getUid(), constraints.getStart(), constraints.getEnd(), constraints.getStatus(), constraints.getType(), pageable).getContent();
        List<TransactionResponse> responses = transactions.stream().map((transaction) -> {
            return new TransactionResponse(transaction.getTransactionId().toString(), transaction.getTxnType(), transaction.getAmount(), transaction.getStatus(), transaction.getDescription(), transaction.getCreated_at());
        }).toList();
        return new MyTransactionResponse(transactionRepository.getByUserId(constraints.getUid(), constraints.getStart(), constraints.getEnd(), constraints.getStatus(), constraints.getType(), pageable).getTotalPages(),
                transactionRepository.getByUserId(constraints.getUid(), constraints.getStart(), constraints.getEnd(), constraints.getStatus(), constraints.getType(), pageable).getTotalElements(),
                transactionRepository.getByUserId(constraints.getUid(), constraints.getStart(), constraints.getEnd(), constraints.getStatus(), constraints.getType(), pageable).getNumber(),
                responses);
    }

    @Override
    @Transactional
    public PreferenceResponse updateMyPreference(PreferencesDTO request){
        Preferences preference = prefRepo.findById(UUID.fromString(request.getPreference_id())).orElseThrow(() -> new RuntimeException("Not found"));
        preference.setTheme(request.getTheme());
        preference.setCurrency_preference(request.getCurrency());
        preference.setNotificationEnabled(request.getEnable_notifications());
        preference.setUpdatedAt(Timestamp.from(Instant.now()));
        prefRepo.save(preference);
        createLogEntry(preference.getUser(), "Update", "User updated app preferences");
        return new PreferenceResponse(request.getPreference_id(), request.getTheme(), request.getCurrency(), request.getEnable_notifications(), preference.getCreatedAt(), preference.getUpdatedAt());
    }

    @Override
    public PreferenceResponse getMyPreferences(String uid){
        Preferences preference = prefRepo.getMyPreference(UUID.fromString(uid));
        return new PreferenceResponse(preference.getPreferenceId().toString(), preference.getTheme(), preference.getCurrency_preference(), preference.getNotificationEnabled(), preference.getCreatedAt(), preference.getUpdatedAt());
    }

    @Override
    @Transactional
    public PreferenceResponse setToDefault(String preference_id){
        Preferences preference = prefRepo.findById(UUID.fromString(preference_id)).orElseThrow(() -> new RuntimeException("Not found"));
        preference.setTheme("light");
        preference.setCurrency_preference("INR");
        preference.setNotificationEnabled(false);
        preference.setUpdatedAt(Timestamp.from(Instant.now()));
        prefRepo.save(preference);
        createLogEntry(preference.getUser(), "Update", "Preferences set to default by user");
        return new PreferenceResponse(preference.getPreferenceId().toString(), preference.getTheme(), preference.getCurrency_preference(), preference.getNotificationEnabled(), preference.getCreatedAt(), preference.getUpdatedAt());
    }

    public void createLogEntry(UserModel user, String action, String details){
        Logs newEntry = new Logs();
        newEntry.setUser(user);
        newEntry.setAction(action);
        newEntry.setDetails(details);
        logsRepo.save(newEntry);
    }
}
