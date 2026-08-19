package com.engine.transactional.infrastructure.rest;

import com.engine.transactional.application.dto.TransactionRequest;
import com.engine.transactional.infrastructure.persistence.AccountJpaEntity;
import com.engine.transactional.infrastructure.persistence.AccountJpaRepository;
import com.engine.transactional.infrastructure.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TransactionControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountJpaRepository accountJpaRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private String validToken;
    private Long sourceId;
    private Long targetId;

    @BeforeEach
    void setUp() {
        accountJpaRepository.deleteAll();

        AccountJpaEntity source = AccountJpaEntity.builder()
                .accountNumber("ACC-IT-1")
                .balance(new BigDecimal("500.00"))
                .currency("USD")
                .build();
        sourceId = accountJpaRepository.save(source).getId();

        AccountJpaEntity target = AccountJpaEntity.builder()
                .accountNumber("ACC-IT-2")
                .balance(new BigDecimal("100.00"))
                .currency("USD")
                .build();
        targetId = accountJpaRepository.save(target).getId();

        UserDetails userDetails = new User("testuser", "password", Collections.emptyList());
        validToken = "Bearer " + io.jsonwebtoken.Jwts.builder()
                .subject("testuser")
                .issuedAt(new java.util.Date(System.currentTimeMillis()))
                .expiration(new java.util.Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor("8a9b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6A7B8C9D0E1F".getBytes()))
                .compact();
    }

    @Test
    void processTransaction_Success() throws Exception {
        TransactionRequest request = new TransactionRequest(
                sourceId, targetId, new BigDecimal("100.00"), "USD", "REF-IT"
        );

        mockMvc.perform(post("/api/v1/transactions")
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.amount").value(100.00));
    }

    @Test
    void processTransaction_Unauthorized() throws Exception {
        TransactionRequest request = new TransactionRequest(
                sourceId, targetId, new BigDecimal("100.00"), "USD", "REF-IT"
        );

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void processTransaction_ValidationFailed() throws Exception {
        TransactionRequest request = new TransactionRequest(
                sourceId, targetId, new BigDecimal("-10.00"), "USD", "REF-IT"
        );

        mockMvc.perform(post("/api/v1/transactions")
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:engine:validation-error"))
                .andExpect(jsonPath("$.invalidParams.amount").exists());
    }
}
