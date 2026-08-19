package com.engine.transactional.application.service;

import com.engine.transactional.application.dto.TransactionRequest;
import com.engine.transactional.application.dto.TransactionResponse;
import com.engine.transactional.domain.exception.DomainException;
import com.engine.transactional.domain.model.Account;
import com.engine.transactional.domain.model.Transaction;
import com.engine.transactional.domain.repository.AccountRepository;
import com.engine.transactional.domain.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public TransactionResponse processTransaction(TransactionRequest request) {
        if (request.sourceAccountId().equals(request.targetAccountId())) {
            throw new DomainException("Source and target accounts must be different", "SAME_ACCOUNT");
        }

        Account sourceAccount = accountRepository.findById(request.sourceAccountId())
                .orElseThrow(() -> new DomainException("Source account not found", "ACCOUNT_NOT_FOUND"));

        Account targetAccount = accountRepository.findById(request.targetAccountId())
                .orElseThrow(() -> new DomainException("Target account not found", "ACCOUNT_NOT_FOUND"));

        if (!sourceAccount.getCurrency().equals(request.currency()) || 
            !targetAccount.getCurrency().equals(request.currency())) {
            throw new DomainException("Currency mismatch", "CURRENCY_MISMATCH");
        }

        // Domain logic: perform debit and credit
        try {
            sourceAccount.debit(request.amount());
            targetAccount.credit(request.amount());
        } catch (IllegalStateException e) {
            throw new DomainException(e.getMessage(), "INSUFFICIENT_FUNDS");
        }

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        Transaction transaction = Transaction.builder()
                .sourceAccountId(sourceAccount.getId())
                .targetAccountId(targetAccount.getId())
                .amount(request.amount())
                .currency(request.currency())
                .status(Transaction.TransactionStatus.COMPLETED)
                .reference(request.reference())
                .timestamp(LocalDateTime.now())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        return mapToResponse(savedTransaction);
    }

    @Override
    public TransactionResponse getTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new DomainException("Transaction not found", "TRANSACTION_NOT_FOUND"));
        
        return mapToResponse(transaction);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSourceAccountId(),
                transaction.getTargetAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus().name(),
                transaction.getReference(),
                transaction.getTimestamp()
        );
    }
}
