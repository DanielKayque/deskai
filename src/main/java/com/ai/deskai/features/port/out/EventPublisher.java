package com.ai.deskai.features.port.out;

import com.ai.deskai.domain.model.OutboxEvent;

public interface EventPublisher {

    /**
     * Publica o evento e só retorna quando o broker confirmou que ele está numa fila.
     *
     * @throws EventPublishException se não houver essa garantia (nack, sem rota, timeout, falha de canal)
     */
    void publish(OutboxEvent event);
}
