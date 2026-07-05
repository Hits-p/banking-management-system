package com.portfolio.banking.service;

import com.portfolio.banking.dto.account.AccountCreateRequest;
import com.portfolio.banking.dto.account.AccountResponse;
import com.portfolio.banking.dto.account.BalanceResponse;
import com.portfolio.banking.entity.BankAccount;
import com.portfolio.banking.entity.Transaction;
import com.portfolio.banking.entity.User;
import com.portfolio.banking.entity.enums.TransactionType;
import com.portfolio.banking.exception.BadRequestException;
import com.portfolio.banking.exception.ResourceNotFoundException;
import com.portfolio.banking.exception.UnauthorizedActionException;
import com.portfolio.banking.repository.BankAccountRepository;
import com.portfolio.banking.repository.TransactionRepository;
import com.portfolio.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BankAccountService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public AccountResponse createAccount(String userEmail, AccountCreateRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));

        BankAccount account = BankAccount.builder()
                .accountNumber(generateUniqueAccountNumber())
                .accountHolderName(request.accountHolderName().trim())
                .balance(normalizeMoney(request.initialDeposit()))
                .user(user)
                .build();

        BankAccount savedAccount = bankAccountRepository.save(account);
        if (savedAccount.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            transactionRepository.save(Transaction.builder()
                    .transactionReference(nextReference())
                    .account(savedAccount)
                    .type(TransactionType.DEPOSIT)
                    .amount(savedAccount.getBalance())
                    .balanceAfter(savedAccount.getBalance())
                    .description("Initial account deposit")
                    .build());
        }

        return toResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccounts(String userEmail) {
        return bankAccountRepository.findByUserEmail(userEmail)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String userEmail, String accountNumber) {
        BankAccount account = findAccount(accountNumber);
        validateOwnership(account, userEmail);
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String userEmail, String accountNumber) {
        BankAccount account = findAccount(accountNumber);
        validateOwnership(account, userEmail);
        return new BalanceResponse(account.getAccountNumber(), account.getBalance());
    }

    AccountResponse toResponse(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }

    BankAccount findAccount(String accountNumber) {
        return bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    void validateOwnership(BankAccount account, String userEmail) {
        if (!account.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new UnauthorizedActionException("You do not own this account");
        }
    }

    BigDecimal normalizeMoney(BigDecimal amount) {
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new BadRequestException("Amount must have up to 2 decimal places");
        }
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "10" + (1_000_000_000L + Math.abs(SECURE_RANDOM.nextLong() % 9_000_000_000L));
        } while (bankAccountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private String nextReference() {
        return "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}
