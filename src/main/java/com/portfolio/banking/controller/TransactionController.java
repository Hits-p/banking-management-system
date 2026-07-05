package com.portfolio.banking.controller;

import com.portfolio.banking.dto.transaction.DepositRequest;
import com.portfolio.banking.dto.transaction.TransactionResponse;
import com.portfolio.banking.dto.transaction.TransferRequest;
import com.portfolio.banking.dto.transaction.WithdrawRequest;
import com.portfolio.banking.service.TransactionService;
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
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            Principal principal,
            @Valid @RequestBody DepositRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.deposit(principal.getName(), request));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            Principal principal,
            @Valid @RequestBody WithdrawRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.withdraw(principal.getName(), request));
    }

    @PostMapping("/transfer")
    public ResponseEntity<List<TransactionResponse>> transfer(
            Principal principal,
            @Valid @RequestBody TransferRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.transfer(principal.getName(), request));
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getHistory(
            Principal principal,
            @PathVariable String accountNumber
    ) {
        return ResponseEntity.ok(transactionService.getHistory(principal.getName(), accountNumber));
    }
}
