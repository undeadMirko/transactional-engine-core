package com.engine.transactional.domain.repository;

import com.engine.transactional.domain.model.Account;
import java.util.Optional;

public interface AccountRepository {
    Optional<Account> findById(Long id);
    Optional<Account> findByAccountNumber(String accountNumber);
    Account save(Account account);
    boolean existsByAccountNumber(String accountNumber);
}
