package com.programmingtechie.orderservice.listener;

import com.programmingtechie.orderservice.event.OrderPlacedEvent;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderPlacedEventListener {

    // KafkaTemplate used to send messages to Kafka topic
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    // Micrometer Observation registry for tracing/monitoring
    private final ObservationRegistry observationRegistry;

    /**
     * This method listens for OrderPlacedEvent (published inside the system).
     * When an order is placed, this listener will send a message to Kafka.
     */
    @EventListener
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Order Placed Event Received, Sending OrderPlacedEvent to notificationTopic: {}", event.getOrderNumber());

        try {
            // Create an observation for monitoring the Kafka message sending process
            Observation.createNotStarted("notification-topic", this.observationRegistry)
                    .observeChecked(() -> {
                        // Send message asynchronously to Kafka topic
                        CompletableFuture<SendResult<String, OrderPlacedEvent>> future =
                                kafkaTemplate.send("notificationTopic",
                                        new OrderPlacedEvent(event.getOrderNumber()));

                        // Handle success or failure of Kafka send
                        return future.handle((result, throwable) -> {
                            if (throwable != null) {
                                log.error("Failed to send message to Kafka for order: {}", event.getOrderNumber(), throwable);
                            } else {
                                log.info("Message sent successfully to Kafka for order: {}", event.getOrderNumber());
                            }
                            return CompletableFuture.completedFuture(result);
                        });
                    }).get(); // wait for the observation to complete
        } catch (InterruptedException | ExecutionException e) {
            // Restore interrupted state and throw runtime exception
            Thread.currentThread().interrupt();
            throw new RuntimeException("Error while sending message to Kafka", e);
        }
    }
}
