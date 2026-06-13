--liquibase formatted sql

--changeset marco:2
CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    user_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP
);