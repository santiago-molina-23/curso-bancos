package com.bank.service;

import com.bank.entity.Account;
import com.bank.entity.Transaction;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepo;
    private final TransactionRepository transactionRepo;

    public AccountServiceImpl(AccountRepository accountRepo, TransactionRepository transactionRepo) {
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
    }

    @Override
    @Transactional
    public Account createAccount(String owner, BigDecimal initialBalance) {
        return accountRepo.save(new Account(owner, initialBalance));
    }

    @Override
    public Account getAccount(Long id) {
        return accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found: " + id));
    }

    @Override
    public List<Account> getAllAccounts() {
        return accountRepo.findAll();
    }

    @Override
    @Transactional
    public Account deposit(Long id, BigDecimal amount) {
        Account account = getAccount(id);
        account.setBalance(account.getBalance().add(amount));
        transactionRepo.save(new Transaction(account, "DEPOSIT", amount));
        return accountRepo.save(account);
    }

    @Override
    @Transactional
    public Account withdraw(Long id, BigDecimal amount) {
        Account account = getAccount(id);
        if (account.getBalance().compareTo(amount) < 0)
            throw new RuntimeException("Insufficient funds");
        account.setBalance(account.getBalance().subtract(amount));
        transactionRepo.save(new Transaction(account, "WITHDRAWAL", amount));
        return accountRepo.save(account);
    }

    @Override
    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        withdraw(fromId, amount);
        deposit(toId, amount);
        transactionRepo.save(new Transaction(getAccount(fromId), "TRANSFER", amount));
    }

    @Override
    public List<Transaction> getTransactions(Long accountId) {
        return transactionRepo.findByAccountId(accountId);
    }
}
