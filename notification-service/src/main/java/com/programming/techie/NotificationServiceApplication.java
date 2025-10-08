package com.programming.techie;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;

/**
 * Main class for Notification Service.
 * This service listens to Kafka topic events and logs/handles notifications.
 */
@SpringBootApplication  // Marks this class as a Spring Boot application
@Slf4j                  // Provides a logger instance for logging
@RequiredArgsConstructor // Generates a constructor for all final fields (dependency injection)
public class NotificationServiceApplication {

    // Micrometer component used for creating and managing Observations (metrics/traces)
    private final ObservationRegistry observationRegistry;

    // Tracer is used to get tracing information (like traceId, spanId) for distributed tracing
    private final Tracer tracer;

    /**
     * Main entry point of the Spring Boot application
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

    /**
     * Kafka listener method.
     * Listens to the topic "notificationTopic" and executes when a message is received.
     *
     * @param orderPlacedEvent - the event received from Kafka (represents an order placed)
     */
    @KafkaListener(topics = "notificationTopic")
    public void handleNotification(OrderPlacedEvent orderPlacedEvent) {
        // Create an Observation named "on-message" (for monitoring/tracing) but not started yet
        Observation.createNotStarted("on-message", this.observationRegistry).observe(() -> {
            // Log the full event object received
            log.info("Got message <{}>", orderPlacedEvent);

            // Log the traceId (helps to correlate logs across microservices)
            log.info("TraceId- {}, Received Notification for Order - {}",
                    this.tracer.currentSpan().context().traceId(),
                    orderPlacedEvent.getOrderNumber());
        });

        // TODO: Add business logic here, e.g., sending out an email notification
    }
}
