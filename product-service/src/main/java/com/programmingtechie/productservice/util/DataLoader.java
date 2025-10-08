package com.programmingtechie.productservice.util;

import com.programmingtechie.productservice.model.Product;
import com.programmingtechie.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
// This class implements CommandLineRunner, which allows code execution after
// the Spring Boot application has started.

    private final ProductRepository productRepository;
    // Repository used to perform CRUD operations on the Product table.

    @Override
    public void run(String... args) throws Exception {
        // This method runs automatically at application startup.

        if (productRepository.count() < 1) {
            // Checks if the product table is empty (no records).

            Product product = new Product();
            // Creates a new Product object.

            product.setName("iPhone 13");
            // Sets the product name.

            product.setDescription("iPhone 13");
            // Sets the product description.

            product.setPrice(BigDecimal.valueOf(1000));
            // Sets the product price as 1000 (BigDecimal is used for precision in money values).

            productRepository.save(product);
            // Saves the product into the database.
        }
    }
}