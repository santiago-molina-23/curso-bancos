package com.bank.service;

import com.bank.entity.Account;
import com.bank.entity.Transaction;
import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    Account createAccount(String owner, BigDecimal initialBalance);
    Account getAccount(Long id);
    List<Account> getAllAccounts();
    Account deposit(Long id, BigDecimal amount);
    Account withdraw(Long id, BigDecimal amount);
    void transfer(Long fromId, Long toId, BigDecimal amount);
    List<Transaction> getTransactions(Long accountId);
}
