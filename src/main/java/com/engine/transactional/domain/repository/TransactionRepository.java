package com.engine.transactional.domain.repository;

import com.engine.transactional.domain.model.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    Optional<Transaction> findById(Long id);
    List<Transaction> findBySourceAccountIdOrTargetAccountId(Long accountId);
}
