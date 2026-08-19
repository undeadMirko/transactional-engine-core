package com.engine.transactional.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
    Long id,
    Long sourceAccountId,
    Long targetAccountId,
    BigDecimal amount,
    String currency,
    String status,
    String reference,
    LocalDateTime timestamp
) {}
