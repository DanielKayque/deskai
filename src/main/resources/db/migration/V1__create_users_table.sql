CREATE TABLE users(
    id UUID PRIMARY KEY,
    keycloak_id UUID NOT NULL UNIQUE,
    preferred_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL
);