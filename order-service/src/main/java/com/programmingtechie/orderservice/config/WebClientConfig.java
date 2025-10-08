package com.programmingtechie.orderservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
// Marks this class as a Spring configuration class.
// Tells Spring that this class provides bean definitions.

public class WebClientConfig {

    @Bean
    // Defines a Spring bean. The returned object will be managed by Spring IoC container.

    @LoadBalanced
    // Enables client-side load balancing using Spring Cloud LoadBalancer (or Ribbon if used).
    // When calling another service by its name (e.g., "http://inventory-service"), 
    // it will automatically resolve to available service instances from Eureka or discovery server.

    public WebClient.Builder webClientBuilder() {
        // Defines a bean of type WebClient.Builder (reactive HTTP client).

        return WebClient.builder();
        // Returns a WebClient builder instance.
        // Other services can inject this builder and build WebClient objects to make HTTP calls.
    }
}

