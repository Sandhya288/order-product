package com.programming.techie;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;

/**
 * This class is a Spring @Configuration class used to 
 * manually enable Observability for Kafka listeners.
 *
 * Observability (metrics/tracing/logging) allows us to 
 * monitor and trace Kafka message consumption.
 */
@Configuration(proxyBeanMethods = false)  // Marks this as a Spring configuration class; proxyBeanMethods=false improves performance
@RequiredArgsConstructor  // Lombok generates a constructor for all final fields
public class ManualConfiguration {

    // Injected Kafka listener container factory that manages Kafka consumers
    private final ConcurrentKafkaListenerContainerFactory concurrentKafkaListenerContainerFactory;

    /**
     * The @PostConstruct method runs automatically
     * after the Spring bean is created and dependencies are injected.
     * 
     * Here, we enable observation (metrics/tracing) for the Kafka listener containers
     * so that their behavior can be monitored (useful for debugging, monitoring, and observability tools).
     */
    @PostConstruct
    void setup() {
        // Enabling observation (metrics & tracing) for Kafka listener container properties
        this.concurrentKafkaListenerContainerFactory
                .getContainerProperties()
                .setObservationEnabled(true);
    }
}
