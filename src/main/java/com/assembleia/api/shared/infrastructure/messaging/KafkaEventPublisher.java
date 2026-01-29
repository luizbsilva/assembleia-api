package com.assembleia.api.shared.infrastructure.messaging;

import com.assembleia.api.config.AppProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final AppProperties properties;

    public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, AppProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
    }

    public void publishVotoRegistrado(VotoRegistradoEvent event) {
        String topic = properties.kafka().topics().votoRegistrado();
        kafkaTemplate.send(topic, String.valueOf(event.pautaId()), event);
    }

    public void publishSessaoEncerrada(SessaoEncerradaEvent event) {
        String topic = properties.kafka().topics().sessaoEncerrada();
        kafkaTemplate.send(topic, String.valueOf(event.pautaId()), event);
    }
}
