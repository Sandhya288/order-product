package com.programmingtechie.inventoryservice.controller;

import com.programmingtechie.inventoryservice.dto.InventoryResponse;
import com.programmingtechie.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
// Marks this class as a REST controller in Spring.
// It combines @Controller + @ResponseBody, so all methods return JSON/XML responses directly.

@RequestMapping("/api/inventory")
// Sets the base URL path for all APIs in this controller.
// All endpoints here will start with "/api/inventory".

@RequiredArgsConstructor
// Lombok annotation: generates a constructor with required (final) fields.
// Here, it will inject the InventoryService dependency automatically.

@Slf4j
// Lombok annotation: enables logging using SLF4J (log object is created automatically).

public class InventoryController {

    private final InventoryService inventoryService;
    // Dependency injection: Service layer that handles the inventory logic.
    // Marked 'final' so Lombok injects it via the constructor.

    // Example endpoint call:
    // http://localhost:8082/api/inventory/iphone-13,iphone13-red
    // or
    // http://localhost:8082/api/inventory?skuCode=iphone-13&skuCode=iphone13-red

    @GetMapping
    // Maps HTTP GET requests to this method.
    // Since no extra path is given, it responds to "/api/inventory".

    @ResponseStatus(HttpStatus.OK)
    // Sets the HTTP response status to 200 OK when this method executes successfully.

    public List<InventoryResponse> isInStock(@RequestParam List<String> skuCode) {
        // Defines a REST endpoint method that accepts multiple query params (?skuCode=...).
        // skuCode parameter is a list, so you can pass multiple skuCode values.

        log.info("Received inventory check request for skuCode: {}", skuCode);
        // Logs the request data for debugging/monitoring.

        return inventoryService.isInStock(skuCode);
        // Calls the service layer method to check if the given SKUs are in stock.
        // Returns a list of InventoryResponse objects (converted to JSON in the response).
    }
}

