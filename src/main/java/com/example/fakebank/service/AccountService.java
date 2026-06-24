package com.example.fakebank.service;

import com.example.fakebank.dto.AccountResponse;
import com.example.fakebank.dto.BalanceResponse;
import com.example.fakebank.dto.CreateAccountRequest;
import com.example.fakebank.dto.MoneyOperationRequest;
import com.example.fakebank.dto.TransactionResponse;
import com.example.fakebank.dto.TransferRequest;
import com.example.fakebank.entity.Account;
import com.example.fakebank.entity.BankTransaction;
import com.example.fakebank.entity.TransactionType;
import com.example.fakebank.entity.User;
import com.example.fakebank.exception.ApiException;
import com.example.fakebank.repository.AccountRepository;
import com.example.fakebank.repository.TransactionRepository;
import com.example.fakebank.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AccountResponse createAccount(Long ownerId, CreateAccountRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Account account = new Account(generateAccountNumber(), request.currency(), owner);
        return toAccountResponse(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccounts(Long ownerId) {
        return accountRepository.findAllByOwnerIdOrderByIdAsc(ownerId)
                .stream()
                .map(this::toAccountResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(Long ownerId, Long accountId) {
        Account account = getOwnedAccount(ownerId, accountId);
        return new BalanceResponse(account.getId(), account.getCurrency(), account.getBalance());
    }

    @Transactional
    public AccountResponse deposit(Long ownerId, Long accountId, MoneyOperationRequest request) {
        Account account = getOwnedAccount(ownerId, accountId);
        BigDecimal amount = normalizeAmount(request.amount());
        account.deposit(amount);
        transactionRepository.save(new BankTransaction(account, TransactionType.DEPOSIT, amount, "Deposit"));
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse withdraw(Long ownerId, Long accountId, MoneyOperationRequest request) {
        Account account = getOwnedAccount(ownerId, accountId);
        BigDecimal amount = normalizeAmount(request.amount());
        ensureEnoughMoney(account, amount);
        account.withdraw(amount);
        transactionRepository.save(new BankTransaction(account, TransactionType.WITHDRAW, amount, "Withdraw"));
        return toAccountResponse(account);
    }

    @Transactional
    public void transfer(Long ownerId, TransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot transfer to the same account");
        }
        Account from = getOwnedAccount(ownerId, request.fromAccountId());
        Account to = accountRepository.findById(request.toAccountId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Target account not found"));
        if (from.getCurrency() != to.getCurrency()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Transfers between different currencies are not supported yet");
        }

        BigDecimal amount = normalizeAmount(request.amount());
        ensureEnoughMoney(from, amount);
        from.withdraw(amount);
        to.deposit(amount);

        String outDescription = "Transfer to account " + to.getAccountNumber();
        String inDescription = "Transfer from account " + from.getAccountNumber();
        transactionRepository.save(new BankTransaction(from, TransactionType.TRANSFER_OUT, amount, outDescription));
        transactionRepository.save(new BankTransaction(to, TransactionType.TRANSFER_IN, amount, inDescription));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(Long ownerId, Long accountId) {
        List<BankTransaction> transactions = accountId == null
                ? transactionRepository.findAllByAccountOwnerIdOrderByCreatedAtDesc(ownerId)
                : transactionRepository.findAllByAccountIdAndAccountOwnerIdOrderByCreatedAtDesc(accountId, ownerId);
        return transactions.stream().map(this::toTransactionResponse).toList();
    }

    private Account getOwnedAccount(Long ownerId, Long accountId) {
        return accountRepository.findByIdAndOwnerId(accountId, ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private void ensureEnoughMoney(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough money on account");
        }
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "FB" + RANDOM.nextLong(1_000_000_000_000L, 9_999_999_999_999L);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private AccountResponse toAccountResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCurrency(),
                account.getCurrency().getDisplayName(),
                account.getBalance()
        );
    }

    private TransactionResponse toTransactionResponse(BankTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
