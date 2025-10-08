package com.programmingtechie.inventoryservice.service;

import com.programmingtechie.inventoryservice.dto.InventoryResponse;
import com.programmingtechie.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
// Marks this class as a Spring service component.
// It will be detected during component scanning and managed by Spring's IoC container.

@RequiredArgsConstructor
// Lombok: generates a constructor with required (final) fields.
// Here, it will inject InventoryRepository automatically.

@Slf4j
// Lombok: provides a log object for logging (log.info, log.error, etc.).

public class InventoryService {

    private final InventoryRepository inventoryRepository;
    // Repository to interact with the database for Inventory data.
    // Since it's final, Lombok's @RequiredArgsConstructor injects it automatically.

    @Transactional(readOnly = true)
    // Ensures this method runs inside a database transaction.
    // readOnly = true → Improves performance (no dirty checks, no unnecessary locking).

    @SneakyThrows
    // Lombok: lets you throw checked exceptions without explicitly declaring them.
    // (Not recommended for production unless really needed).

    public List<InventoryResponse> isInStock(List<String> skuCode) {
        // Method to check if given skuCodes are available in stock.
        // Takes a list of skuCodes as input.

        log.info("Checking Inventory");
        // Logs that the stock check process has started.

        return inventoryRepository.findBySkuCodeIn(skuCode).stream()
                // Calls repository to fetch all inventory items matching given skuCodes.
                // Returns a list of Inventory entities, then converts it to a stream.

                .map(inventory ->
                        // Maps each Inventory entity to an InventoryResponse DTO.

                        InventoryResponse.builder()
                                // Uses Lombok Builder pattern to construct InventoryResponse.

                                .skuCode(inventory.getSkuCode())
                                // Sets skuCode field in response from entity's skuCode.

                                .isInStock(inventory.getQuantity() > 0)
                                // Checks if quantity > 0.
                                // If true → product is in stock, else out of stock.

                                .build()
                        // Builds the InventoryResponse object.
                ).toList();
                // Collects all mapped responses into a List and returns it.
    }
}
