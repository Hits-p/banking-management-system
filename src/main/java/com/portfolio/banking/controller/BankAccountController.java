package com.portfolio.banking.controller;

import com.portfolio.banking.dto.account.AccountCreateRequest;
import com.portfolio.banking.dto.account.AccountResponse;
import com.portfolio.banking.dto.account.BalanceResponse;
import com.portfolio.banking.service.BankAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class BankAccountController {

    private final BankAccountService bankAccountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            Principal principal,
            @Valid @RequestBody AccountCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bankAccountService.createAccount(principal.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAccounts(Principal principal) {
        return ResponseEntity.ok(bankAccountService.getAccounts(principal.getName()));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(Principal principal, @PathVariable String accountNumber) {
        return ResponseEntity.ok(bankAccountService.getAccount(principal.getName(), accountNumber));
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getBalance(Principal principal, @PathVariable String accountNumber) {
        return ResponseEntity.ok(bankAccountService.getBalance(principal.getName(), accountNumber));
    }
}
