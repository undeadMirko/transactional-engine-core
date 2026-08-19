-- Create Tables (Spring Boot will also try to create them via ddl-auto=update, but it's good practice to have them here for the init)
CREATE TABLE IF NOT EXISTS accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(255) NOT NULL UNIQUE,
    balance DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    source_account_id BIGINT NOT NULL,
    target_account_id BIGINT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    reference VARCHAR(255),
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Seed Data
INSERT INTO accounts (account_number, balance, currency, created_at, updated_at) VALUES
('ACC-001', 10000.00, 'USD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('ACC-002', 5000.00, 'USD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('ACC-003', 0.00, 'EUR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (account_number) DO NOTHING;
