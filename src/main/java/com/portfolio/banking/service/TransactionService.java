package com.portfolio.banking.service;

import com.portfolio.banking.dto.transaction.DepositRequest;
import com.portfolio.banking.dto.transaction.TransactionResponse;
import com.portfolio.banking.dto.transaction.TransferRequest;
import com.portfolio.banking.dto.transaction.WithdrawRequest;
import com.portfolio.banking.entity.BankAccount;
import com.portfolio.banking.entity.Transaction;
import com.portfolio.banking.entity.enums.TransactionType;
import com.portfolio.banking.exception.BadRequestException;
import com.portfolio.banking.exception.InsufficientBalanceException;
import com.portfolio.banking.exception.ResourceNotFoundException;
import com.portfolio.banking.repository.BankAccountRepository;
import com.portfolio.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final BankAccountService bankAccountService;

    @Transactional
    public TransactionResponse deposit(String userEmail, DepositRequest request) {
        BigDecimal amount = validatePositiveAmount(request.amount());
        BankAccount account = findAccountForUpdate(request.accountNumber());
        bankAccountService.validateOwnership(account, userEmail);

        account.setBalance(account.getBalance().add(amount));
        Transaction transaction = createTransaction(
                account,
                null,
                TransactionType.DEPOSIT,
                amount,
                "Cash deposit",
                nextReference()
        );

        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse withdraw(String userEmail, WithdrawRequest request) {
        BigDecimal amount = validatePositiveAmount(request.amount());
        BankAccount account = findAccountForUpdate(request.accountNumber());
        bankAccountService.validateOwnership(account, userEmail);
        ensureSufficientBalance(account, amount);

        account.setBalance(account.getBalance().subtract(amount));
        Transaction transaction = createTransaction(
                account,
                null,
                TransactionType.WITHDRAWAL,
                amount,
                "Cash withdrawal",
                nextReference()
        );

        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public List<TransactionResponse> transfer(String userEmail, TransferRequest request) {
        if (request.fromAccountNumber().equals(request.toAccountNumber())) {
            throw new BadRequestException("Source and destination accounts must be different");
        }

        BigDecimal amount = validatePositiveAmount(request.amount());
        List<BankAccount> lockedAccounts = findTransferAccountsForUpdate(request.fromAccountNumber(), request.toAccountNumber());
        BankAccount sourceAccount = lockedAccounts.get(0);
        BankAccount targetAccount = lockedAccounts.get(1);

        bankAccountService.validateOwnership(sourceAccount, userEmail);
        ensureSufficientBalance(sourceAccount, amount);

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
        targetAccount.setBalance(targetAccount.getBalance().add(amount));

        String reference = nextReference();
        Transaction debit = createTransaction(
                sourceAccount,
                targetAccount,
                TransactionType.TRANSFER_OUT,
                amount,
                "Transfer to account " + targetAccount.getAccountNumber(),
                reference
        );
        Transaction credit = createTransaction(
                targetAccount,
                sourceAccount,
                TransactionType.TRANSFER_IN,
                amount,
                "Transfer from account " + sourceAccount.getAccountNumber(),
                reference
        );

        return transactionRepository.saveAll(List.of(debit, credit))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getHistory(String userEmail, String accountNumber) {
        BankAccount account = bankAccountService.findAccount(accountNumber);
        bankAccountService.validateOwnership(account, userEmail);

        return transactionRepository.findByAccountAccountNumberOrderByCreatedAtDesc(accountNumber)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Transaction createTransaction(
            BankAccount account,
            BankAccount relatedAccount,
            TransactionType type,
            BigDecimal amount,
            String description,
            String reference
    ) {
        return Transaction.builder()
                .transactionReference(reference)
                .account(account)
                .relatedAccount(relatedAccount)
                .type(type)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .description(description)
                .build();
    }

    private BankAccount findAccountForUpdate(String accountNumber) {
        return bankAccountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    private List<BankAccount> findTransferAccountsForUpdate(String fromAccountNumber, String toAccountNumber) {
        String firstAccountNumber = fromAccountNumber.compareTo(toAccountNumber) < 0 ? fromAccountNumber : toAccountNumber;
        String secondAccountNumber = fromAccountNumber.equals(firstAccountNumber) ? toAccountNumber : fromAccountNumber;

        BankAccount firstLockedAccount = findAccountForUpdate(firstAccountNumber);
        BankAccount secondLockedAccount = findAccountForUpdate(secondAccountNumber);

        if (fromAccountNumber.equals(firstLockedAccount.getAccountNumber())) {
            return List.of(firstLockedAccount, secondLockedAccount);
        }
        return List.of(secondLockedAccount, firstLockedAccount);
    }

    private BigDecimal validatePositiveAmount(BigDecimal amount) {
        BigDecimal normalizedAmount = bankAccountService.normalizeMoney(amount);
        if (normalizedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be greater than zero");
        }
        return normalizedAmount;
    }

    private void ensureSufficientBalance(BankAccount account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for this transaction");
        }
    }

    private String nextReference() {
        return "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private TransactionResponse toResponse(Transaction transaction) {
        BankAccount relatedAccount = transaction.getRelatedAccount();
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getAccount().getAccountNumber(),
                relatedAccount == null ? null : relatedAccount.getAccountNumber(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
