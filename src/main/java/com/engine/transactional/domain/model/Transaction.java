package com.engine.transactional.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private Long id;
    private Long sourceAccountId;
    private Long targetAccountId;
    private BigDecimal amount;
    private String currency;
    private TransactionStatus status;
    private String reference;
    private LocalDateTime timestamp;
    
    public enum TransactionStatus {
        PENDING,
        COMPLETED,
        FAILED
    }
}
