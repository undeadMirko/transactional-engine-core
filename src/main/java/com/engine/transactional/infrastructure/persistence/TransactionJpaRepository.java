package com.engine.transactional.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionJpaRepository extends JpaRepository<TransactionJpaEntity, Long> {
    List<TransactionJpaEntity> findBySourceAccountIdOrTargetAccountId(Long sourceAccountId, Long targetAccountId);
}
