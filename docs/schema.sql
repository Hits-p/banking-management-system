CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE bank_accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) NOT NULL,
    account_holder_name VARCHAR(100) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT uk_bank_accounts_account_number UNIQUE (account_number),
    CONSTRAINT fk_bank_accounts_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_reference VARCHAR(50) NOT NULL,
    type VARCHAR(30) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    balance_after DECIMAL(19, 2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    account_id BIGINT NOT NULL,
    related_account_id BIGINT NULL,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES bank_accounts(id),
    CONSTRAINT fk_transactions_related_account FOREIGN KEY (related_account_id) REFERENCES bank_accounts(id)
);

CREATE INDEX idx_transactions_account_created_at ON transactions(account_id, created_at);
CREATE INDEX idx_transactions_reference ON transactions(transaction_reference);
