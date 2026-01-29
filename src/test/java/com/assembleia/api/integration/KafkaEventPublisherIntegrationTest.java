package com.assembleia.api.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.assembleia.api.config.AppProperties;
import com.assembleia.api.shared.infrastructure.messaging.KafkaEventPublisher;
import com.assembleia.api.shared.infrastructure.messaging.VotoRegistradoEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("it")
@EnabledIfEnvironmentVariable(named = "KAFKA_BOOTSTRAP_SERVERS", matches = ".+")
class KafkaEventPublisherIntegrationTest {

    @Autowired
    private KafkaEventPublisher eventPublisher;

    @Autowired
    private AppProperties properties;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void devePublicarEventoNoKafka() throws Exception {
        String topic = properties.kafka().topics().votoRegistrado();
        String bootstrapServers = System.getenv("KAFKA_BOOTSTRAP_SERVERS");
        assertNotNull(bootstrapServers);

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, "assembleia-it",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName(),
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName()
        ))) {
            consumer.subscribe(java.util.List.of(topic));
            VotoRegistradoEvent event = new VotoRegistradoEvent(
                    1L,
                    100L,
                    "associado-1",
                    "12345678901",
                    "SIM",
                    OffsetDateTime.now()
            );
            eventPublisher.publishVotoRegistrado(event);

            ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(5));
            assertFalse(records.isEmpty());
            ConsumerRecord<String, String> record = records.iterator().next();
            JsonNode node = objectMapper.readTree(record.value());
            assertNotNull(node.get("pautaId"));
        }
    }
}
