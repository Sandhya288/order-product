package com.programmingtechie.inventoryservice.util;

import com.programmingtechie.inventoryservice.model.Inventory;
import com.programmingtechie.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
// Marks this class as a Spring-managed bean.
// Spring will detect it during component scanning and create an instance at startup.

@RequiredArgsConstructor
// Lombok: generates a constructor for all final fields.
// Here it injects InventoryRepository automatically.

public class DataLoader implements CommandLineRunner {
// Defines DataLoader class which implements CommandLineRunner.
// CommandLineRunner allows code to run once the Spring Boot app has started.

    private final InventoryRepository inventoryRepository;
    // Repository to perform database operations on Inventory table.

    @Override
    public void run(String... args) throws Exception {
        // This method runs automatically after the Spring Boot application context is loaded.
        // It's used to execute startup logic like loading sample data.

        Inventory inventory = new Inventory();
        // Creates a new Inventory object.

        inventory.setSkuCode("iphone_13");
        // Sets SKU code for this inventory item to "iphone_13".

        inventory.setQuantity(100);
        // Sets available quantity for this SKU to 100 (in stock).

        Inventory inventory1 = new Inventory();
        // Creates another Inventory object.

        inventory1.setSkuCode("iphone_13_red");
        // Sets SKU code for this inventory item to "iphone_13_red".

        inventory1.setQuantity(0);
        // Sets available quantity to 0 (out of stock).

        inventoryRepository.save(inventory);
        // Saves first inventory object into the database.

        inventoryRepository.save(inventory1);
        // Saves second inventory object into the database.
    }
}
