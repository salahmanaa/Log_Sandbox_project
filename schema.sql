-- LogSandbox PostgreSQL Schema

-- 1. Table Users
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL, -- 'ADMIN', 'ANALYST', 'VIEWER'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table Log Sources
CREATE TABLE log_sources (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    format VARCHAR(255),
    regex_pattern VARCHAR(512),
    created_by INT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Table Log Files
CREATE TABLE log_files (
    id SERIAL PRIMARY KEY,
    source_id INT REFERENCES log_sources(id) ON DELETE SET NULL,
    filename VARCHAR(255) NOT NULL,
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    size BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL, -- 'UPLOADED', 'PARSING', 'DONE', 'FAILED'
    uploaded_by INT REFERENCES users(id) ON DELETE SET NULL
);

-- 4. Table Log Entries
CREATE TABLE log_entries (
    id SERIAL PRIMARY KEY,
    file_id INT REFERENCES log_files(id) ON DELETE CASCADE,
    timestamp TIMESTAMP NOT NULL,
    level VARCHAR(15) NOT NULL, -- 'INFO', 'WARN', 'ERROR', 'FATAL'
    message TEXT NOT NULL,
    source_host VARCHAR(100),
    raw_line TEXT NOT NULL
);

-- 5. Table Reports
CREATE TABLE reports (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_by INT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    filters_json TEXT,
    is_shared BOOLEAN DEFAULT FALSE,
    share_token VARCHAR(100) UNIQUE
);

-- 6. Table Audit Logs
CREATE TABLE audit_logs (
    id SERIAL PRIMARY KEY,
    method VARCHAR(10) NOT NULL,
    url VARCHAR(255) NOT NULL,
    username VARCHAR(50) NOT NULL,
    ip_address VARCHAR(45) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Seed Initial Users (Passwords are 'admin', 'analyste', and 'viewer' respectively, hashed with BCrypt)
-- Hash for 'admin' : $2a$10$BqxBnNBOkYNZ.0pVcy0UBejJ8l.0YQMt9Qxezzr8g/nTGlCTZs3uu
-- Hash for 'analyste' : $2a$10$XXVwAGll66uWBL21NsmvWOBtyOD.kd/BTg9LDempdGisdRLlpDjCm
-- Hash for 'viewer' : $2a$10$IW/CrSSqz5zm7GnWEIUzA.przMEfyA14jm8b.53zxgTfxhqGQ/NmW
INSERT INTO users (username, email, password_hash, role) VALUES
('admin', 'admin@logsandbox.com', '$2a$10$BqxBnNBOkYNZ.0pVcy0UBejJ8l.0YQMt9Qxezzr8g/nTGlCTZs3uu', 'ADMIN'),
('analyste', 'analyst@logsandbox.com', '$2a$10$XXVwAGll66uWBL21NsmvWOBtyOD.kd/BTg9LDempdGisdRLlpDjCm', 'ANALYST'),
('viewer', 'viewer@logsandbox.com', '$2a$10$IW/CrSSqz5zm7GnWEIUzA.przMEfyA14jm8b.53zxgTfxhqGQ/NmW', 'VIEWER'),
('user1', 'user1@logsandbox.com', '$2a$10$Ql8ZEUjEFHf.mIuuVy2z6eMoLZhFwmlARAK9skehur4dJi18lTCxS', 'VIEWER'),
('user2', 'user2@logsandbox.com', '$2a$10$cMHsLhx65yVjx3lQrTNZDOonNDwZJDQoUL7OxT9gCpcmQpyzSrG/G', 'ANALYST')
ON CONFLICT (username) DO NOTHING;
