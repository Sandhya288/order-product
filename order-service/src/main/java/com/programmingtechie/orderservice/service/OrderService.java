package com.programmingtechie.orderservice.service;

import com.programmingtechie.orderservice.dto.InventoryResponse;
import com.programmingtechie.orderservice.dto.OrderLineItemsDto;
import com.programmingtechie.orderservice.dto.OrderRequest;
import com.programmingtechie.orderservice.event.OrderPlacedEvent;
import com.programmingtechie.orderservice.model.Order;
import com.programmingtechie.orderservice.model.OrderLineItems;
import com.programmingtechie.orderservice.repository.OrderRepository;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service // Marks this class as a Spring service (business logic layer)
@RequiredArgsConstructor // Lombok: generates constructor for all final fields (dependency injection)
@Transactional // Ensures DB operations run inside a transaction
@Slf4j // Lombok: enables logging
public class OrderService {

    // Dependencies injected via constructor
    private final OrderRepository orderRepository; // To interact with DB
    private final WebClient.Builder webClientBuilder; // For making HTTP calls to Inventory Service
    private final ObservationRegistry observationRegistry; // For monitoring/tracing
    private final ApplicationEventPublisher applicationEventPublisher; // For publishing events (Kafka/others)

    /**
     * Main method to place an order
     */
    public String placeOrder(OrderRequest orderRequest) {
        // Create a new Order object
        Order order = new Order();
        // Generate a random unique order number (UUID)
        order.setOrderNumber(UUID.randomUUID().toString());

        // Convert OrderLineItemsDto (from client) → OrderLineItems (DB entity)
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList()
                .stream()
                .map(this::mapToDto) // helper method
                .toList();

        // Add items to the order
        order.setOrderLineItemsList(orderLineItems);

        // Extract SKU codes from order items (to check with Inventory Service)
        List<String> skuCodes = order.getOrderLineItemsList().stream()
                .map(OrderLineItems::getSkuCode)
                .toList();

        /**
         * Step 1: Call Inventory Service to check stock
         * Using Micrometer Observation for monitoring this external call
         */
        Observation inventoryServiceObservation = Observation.createNotStarted("inventory-service-lookup",
                this.observationRegistry);
        inventoryServiceObservation.lowCardinalityKeyValue("call", "inventory-service");

        // Observe the Inventory Service API call
        return inventoryServiceObservation.observe(() -> {
            // Make HTTP GET request to inventory-service with skuCodes
            InventoryResponse[] inventoryResponseArray = webClientBuilder.build().get()
                    .uri("http://inventory-service/api/inventory",
                            uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                    .retrieve()
                    .bodyToMono(InventoryResponse[].class) // Expect response as array of InventoryResponse
                    .block(); // block() → converts reactive response into synchronous call

            // Check if ALL products are in stock
            boolean allProductsInStock = Arrays.stream(inventoryResponseArray)
                    .allMatch(InventoryResponse::isInStock);

            // Step 2: Decision based on stock availability
            if (allProductsInStock) {
                // Save order into DB
                orderRepository.save(order);

                // Step 3: Publish an OrderPlacedEvent (so Kafka Listener can send notification)
                applicationEventPublisher.publishEvent(new OrderPlacedEvent(this, order.getOrderNumber()));

                return "Order Placed"; // Success message
            } else {
                // If any product is out of stock → throw error
                throw new IllegalArgumentException("Product is not in stock, please try again later");
            }
        });
    }

    /**
     * Helper method to convert DTO → Entity
     * (since client sends DTO, but DB needs Entity objects)
     */
    private OrderLineItems mapToDto(OrderLineItemsDto orderLineItemsDto) {
        OrderLineItems orderLineItems = new OrderLineItems();
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());
        return orderLineItems;
    }
}
