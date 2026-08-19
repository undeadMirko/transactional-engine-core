package com.engine.transactional.application.service;

import com.engine.transactional.application.dto.TransactionRequest;
import com.engine.transactional.application.dto.TransactionResponse;
import com.engine.transactional.domain.exception.DomainException;
import com.engine.transactional.domain.model.Account;
import com.engine.transactional.domain.model.Transaction;
import com.engine.transactional.domain.repository.AccountRepository;
import com.engine.transactional.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Account sourceAccount;
    private Account targetAccount;
    private TransactionRequest request;

    @BeforeEach
    void setUp() {
        sourceAccount = Account.builder()
                .id(1L)
                .accountNumber("ACC1")
                .balance(new BigDecimal("100.00"))
                .currency("USD")
                .build();

        targetAccount = Account.builder()
                .id(2L)
                .accountNumber("ACC2")
                .balance(new BigDecimal("50.00"))
                .currency("USD")
                .build();

        request = new TransactionRequest(
                1L,
                2L,
                new BigDecimal("50.00"),
                "USD",
                "REF123"
        );
    }

    @Test
    void processTransaction_Successful() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(targetAccount));

        Transaction savedTx = Transaction.builder()
                .id(100L)
                .sourceAccountId(1L)
                .targetAccountId(2L)
                .amount(new BigDecimal("50.00"))
                .currency("USD")
                .status(Transaction.TransactionStatus.COMPLETED)
                .reference("REF123")
                .timestamp(LocalDateTime.now())
                .build();
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);

        TransactionResponse response = transactionService.processTransaction(request);

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals(new BigDecimal("50.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("100.00"), targetAccount.getBalance());

        verify(accountRepository, times(2)).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void processTransaction_InsufficientFunds() {
        request = new TransactionRequest(1L, 2L, new BigDecimal("200.00"), "USD", "REF123");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(targetAccount));

        DomainException exception = assertThrows(DomainException.class, () -> 
            transactionService.processTransaction(request)
        );

        assertEquals("INSUFFICIENT_FUNDS", exception.getErrorCode());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void processTransaction_SameAccount() {
        request = new TransactionRequest(1L, 1L, new BigDecimal("50.00"), "USD", "REF123");

        DomainException exception = assertThrows(DomainException.class, () -> 
            transactionService.processTransaction(request)
        );

        assertEquals("SAME_ACCOUNT", exception.getErrorCode());
    }
}
