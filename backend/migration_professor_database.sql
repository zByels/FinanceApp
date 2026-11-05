-- USE ESTE ARQUIVO SOMENTE SE VOCÊ JÁ POSSUI O BANCO 'transactions'
-- criado anteriormente com a API original do professor.
-- Faça um backup pelo phpMyAdmin antes de executar.
-- Senão, use apenas database.sql.

CREATE DATABASE IF NOT EXISTS transactions CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE transactions;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(80) NOT NULL,
    color VARCHAR(12) NOT NULL DEFAULT '#64748B',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_category_user_name UNIQUE (user_id, name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(80) NOT NULL,
    type VARCHAR(30) NOT NULL DEFAULT 'Corrente',
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Usuário para manter acessíveis as transações já existentes na tabela antiga.
-- Login após a migração: usuário 'migrado', senha '1234'. Troque a senha após entrar,
-- ou exclua esse usuário se não precisar conservar os registros antigos.
INSERT INTO users (name, username, password_hash)
VALUES ('Dados anteriores', 'migrado', '$2y$12$n5P/w4XqAZUC50pzKp56NetDM28vcvzBiXLgRzB7ogW7/SaVfkO4a')
ON DUPLICATE KEY UPDATE username = VALUES(username);
SET @legacy_user_id = (SELECT id FROM users WHERE username = 'migrado' LIMIT 1);

-- Adiciona colunas somente se ainda não existirem (compatível com tabelas antigas).
DELIMITER $$
DROP PROCEDURE IF EXISTS ensure_finance_column$$
CREATE PROCEDURE ensure_finance_column(IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_definition TEXT)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END$$
CALL ensure_finance_column('transactions', 'user_id', 'BIGINT UNSIGNED NULL')$$
CALL ensure_finance_column('transactions', 'category_id', 'BIGINT UNSIGNED NULL')$$
CALL ensure_finance_column('transactions', 'account_id', 'BIGINT UNSIGNED NULL')$$
DROP PROCEDURE ensure_finance_column$$
DELIMITER ;

ALTER TABLE transactions ENGINE=InnoDB;
UPDATE transactions SET user_id = @legacy_user_id WHERE user_id IS NULL;
ALTER TABLE transactions MODIFY user_id BIGINT UNSIGNED NOT NULL;
ALTER TABLE transactions MODIFY type VARCHAR(20) NOT NULL;
UPDATE transactions
SET type = CASE UPPER(type)
    WHEN 'INCOME' THEN 'INCOME'
    WHEN 'ENTRADA' THEN 'INCOME'
    WHEN 'RECEITA' THEN 'INCOME'
    WHEN 'EXPENSE' THEN 'EXPENSE'
    WHEN 'SAIDA' THEN 'EXPENSE'
    WHEN 'SAÍDA' THEN 'EXPENSE'
    WHEN 'DESPESA' THEN 'EXPENSE'
    ELSE 'EXPENSE'
END;

-- Adiciona os relacionamentos apenas se ainda não existirem.
DELIMITER $$
DROP PROCEDURE IF EXISTS ensure_finance_fk$$
CREATE PROCEDURE ensure_finance_fk(IN p_name VARCHAR(64), IN p_sql TEXT)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.REFERENTIAL_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE() AND CONSTRAINT_NAME = p_name
    ) THEN
        SET @ddl = p_sql;
        PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END$$
CALL ensure_finance_fk('fk_transactions_user', 'ALTER TABLE transactions ADD CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE')$$
CALL ensure_finance_fk('fk_transactions_category', 'ALTER TABLE transactions ADD CONSTRAINT fk_transactions_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL')$$
CALL ensure_finance_fk('fk_transactions_account', 'ALTER TABLE transactions ADD CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL')$$
DROP PROCEDURE ensure_finance_fk$$
DELIMITER ;

-- Os registros antigos ficam no usuário migrado e podem ser consultados no aplicativo.
