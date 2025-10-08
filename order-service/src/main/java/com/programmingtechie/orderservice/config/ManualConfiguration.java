package com.programmingtechie.orderservice.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * In this class we'll add all the manual configuration required for Observability to
 * work.
 */
@Configuration(proxyBeanMethods = false)
// Marks this class as a Spring configuration class.
// proxyBeanMethods = false → small optimization (no CGLIB proxying).
// Spring won’t proxy method calls inside this config, improving performance.

@RequiredArgsConstructor
// Lombok: generates a constructor with required (final) fields.
// Here it injects KafkaTemplate automatically.

public class ManualConfiguration {

    private final KafkaTemplate kafkaTemplate;
    // KafkaTemplate is used to send messages to Kafka topics.
    // Spring Boot will inject the configured KafkaTemplate instance.

    @PostConstruct
    // Marks a method that should run automatically after the bean is created and dependencies are injected.

    void setup() {
        this.kafkaTemplate.setObservationEnabled(true);
        // Enables Micrometer/Observability on the KafkaTemplate.
        // This makes Kafka operations (like producing messages) visible to monitoring tools 
        // such as Prometheus, Zipkin, or Grafana.
    }

}

