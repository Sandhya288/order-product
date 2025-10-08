package com.programmingtechie.inventoryservice.repository;

import com.programmingtechie.inventoryservice.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
// Defines a repository interface for Inventory entity.
// Extends JpaRepository which provides built-in CRUD operations.
// Inventory = entity type, Long = type of primary key (id).
// Example methods from JpaRepository: save(), findAll(), findById(), deleteById(), etc.

    List<Inventory> findBySkuCodeIn(List<String> skuCode);
    // Custom query method using Spring Data JPA naming convention.
    // "findBySkuCodeIn" → Spring will generate SQL automatically:
    // SELECT * FROM inventory WHERE sku_code IN (list of skuCodes);
    // Returns a List of Inventory objects that match any skuCode from the input list.
}

