package com.programmingtechie.orderservice.controller;

import com.programmingtechie.orderservice.dto.OrderRequest;
import com.programmingtechie.orderservice.service.OrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
// Marks this class as a REST controller.
// All methods return JSON/XML responses directly.

@RequestMapping("/api/order")
// Base URL path for all endpoints in this controller: "/api/order".

@RequiredArgsConstructor
// Lombok: generates a constructor for final fields.
// Here it injects OrderService automatically.

@Slf4j
// Lombok: provides a logger object (log.info, log.error, etc.).

public class OrderController {

    private final OrderService orderService;
    // Service layer handling business logic for placing orders.

    @PostMapping
    // Maps HTTP POST requests to this method (at "/api/order").

    @ResponseStatus(HttpStatus.CREATED)
    // Returns HTTP status 201 (Created) when order is successfully placed.

    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethod")
    // Resilience4j CircuitBreaker → prevents calling Inventory service repeatedly if it's down.
    // "inventory" → name of the circuit breaker (configured in application.yml).
    // If service fails too often, CircuitBreaker opens and calls fallbackMethod instead.

    @TimeLimiter(name = "inventory")
    // Sets a time limit for the call.
    // If the call takes too long, it times out and triggers fallbackMethod.

    @Retry(name = "inventory")
    // Automatically retries the call a configured number of times before failing.

    public CompletableFuture<String> placeOrder(@RequestBody OrderRequest orderRequest) {
        // API endpoint: accepts order request in JSON body and places an order.
        // Uses CompletableFuture to run asynchronously (non-blocking).

        log.info("Placing Order");
        // Logs that an order placement request is received.

        return CompletableFuture.supplyAsync(() -> orderService.placeOrder(orderRequest));
        // Runs the order placement logic asynchronously.
        // Calls the service layer and returns a CompletableFuture<String>.
    }

    public CompletableFuture<String> fallbackMethod(OrderRequest orderRequest, RuntimeException runtimeException) {
        // Fallback method called when CircuitBreaker, TimeLimiter, or Retry fails.
        // Signature must match the original method (extra RuntimeException param allowed).

        log.info("Cannot Place Order Executing Fallback logic");
        // Logs that fallback is triggered.

        return CompletableFuture.supplyAsync(() -> 
            "Oops! Something went wrong, please order after some time!");
        // Returns a default response message instead of failing completely.
    }
}

