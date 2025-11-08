package com.shivang.user.controller;

import com.shivang.user.DTOs.*;
import com.shivang.user.enums.TransactionEnum;
import com.shivang.user.enums.TransactionStatus;
import com.shivang.user.model.Preferences;
import com.shivang.user.model.UserModel;
import com.shivang.user.model.Wallet;
import com.shivang.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.UUID;

@RestController
@RequestMapping("user")
public class UserController {
    @Autowired
    private UserService userService;
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserCreateDTO request){
        UserModel response = userService.createUser(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDetails(@PathVariable("id") String id){
        UserModel response = userService.getUserDetails(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable("id") String id, @RequestBody UserCreateDTO request){
        UserModel response = userService.updateProfile(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable("id") String id){
        SuccessMessage message = userService.deleteAccount(id);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/wallet/{id}")
    public ResponseEntity<?> getWalletDetails(@PathVariable("id") String id){
        WalletResponse response = userService.getMyWallet(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/wallet/deposit")
    public ResponseEntity<?> depositWallet(@RequestBody DepositDTO request){
        WalletResponse response = userService.deposit(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/wallet/withdraw")
    public ResponseEntity<?> withdrawWallet(@RequestBody DepositDTO request){
        WalletResponse response = userService.withdraw(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-transactions/{uid}")
    public ResponseEntity<?> getMyTransactions(@PathVariable(value = "uid") String uid,
                                               @RequestParam(defaultValue = "10") Number limit,
                                               @RequestParam(required = false) String start,
                                               @RequestParam(required = false) String end,
                                               @RequestParam(required = false) TransactionStatus status,
                                               @RequestParam(defaultValue = "1") Number page,
                                               @RequestParam(defaultValue = "DESC") String dateSortBy,
                                               @RequestParam(required = false) String amountSort,
                                               @RequestParam(required = false) TransactionEnum type
                                               ){
        TransactionConstraints constraints = new TransactionConstraints(UUID.fromString(uid), limit, page, start != null ? Timestamp.valueOf(start) : null, end != null ? Timestamp.valueOf(end) : null, status, dateSortBy, amountSort, type);
        return ResponseEntity.ok(userService.getMyTransactions(constraints));
    }

    @PutMapping("/preferences")
    public ResponseEntity<?> updatePreferences(@RequestBody PreferencesDTO request){
        return ResponseEntity.ok(userService.updateMyPreference(request));
    }

    @GetMapping("/preferences/{uid}")
    public ResponseEntity<?> getMyPreferences(@PathVariable(value = "uid") String uid){
        return ResponseEntity.ok(userService.getMyPreferences(uid));
    }

    @PutMapping("/preferences/set-default/{preference_id}")
    public ResponseEntity<?> setDefaultPreferences(@PathVariable(value = "preference_id") String preference_id){
        return ResponseEntity.ok(userService.setToDefault(preference_id));
    }
}
