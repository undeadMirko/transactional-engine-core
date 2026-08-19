package com.engine.transactional.application.service;

import com.engine.transactional.application.dto.TransactionRequest;
import com.engine.transactional.application.dto.TransactionResponse;

public interface TransactionService {
    TransactionResponse processTransaction(TransactionRequest request);
    TransactionResponse getTransaction(Long id);
}
