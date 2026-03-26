package com.bank.domain.repository;
import com.bank.domain.model.Account;

public interface AccountRepository {
    Account findById(String id);
    void save(Account account);
}