package com.pablo.scheduling.config;

import com.pablo.scheduling.dto.ConsultationEvent;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka configuration for the scheduling service
 */
@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    private static final String CONSULTATION_TOPIC = "consultation-events";

    /**
     * Configure Kafka admin client
     * @return the configured KafkaAdmin
     */
    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    /**
     * Configure the consultation events topic
     * @return the configured topic
     */
    @Bean
    public NewTopic consultationEventsTopic() {
        return new NewTopic(CONSULTATION_TOPIC, 1, (short) 1);
    }

    /**
     * Configure the producer factory for ConsultationEvent
     * @return the configured ProducerFactory
     */
    @Bean
    public ProducerFactory<String, ConsultationEvent> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    /**
     * Configure the KafkaTemplate for ConsultationEvent
     * @return the configured KafkaTemplate
     */
    @Bean
    public KafkaTemplate<String, ConsultationEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}