--liquibase formatted sql

--changeset marco:3
ALTER TABLE users ADD COLUMN password VARCHAR(255) NOT NULL DEFAULT '';