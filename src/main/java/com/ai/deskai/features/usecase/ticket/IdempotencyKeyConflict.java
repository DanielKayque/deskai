package com.ai.deskai.features.usecase.ticket;

public class IdempotencyKeyConflict extends RuntimeException {
    public IdempotencyKeyConflict(String message) {
        super(message);
    }
}
