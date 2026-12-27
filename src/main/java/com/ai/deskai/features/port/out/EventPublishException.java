package com.ai.deskai.features.port.out;

import java.util.UUID;

/**
 * Lançada quando não há garantia de que o evento chegou a uma fila do broker.
 * Quem chama deve tratar como "não publicado" e tentar de novo depois.
 */
public class EventPublishException extends RuntimeException {

    private final UUID eventId;

    public EventPublishException(UUID eventId, String message) {
        super(message);
        this.eventId = eventId;
    }

    public EventPublishException(UUID eventId, String message, Throwable cause) {
        super(message, cause);
        this.eventId = eventId;
    }

    public UUID getEventId() {
        return eventId;
    }
}
