package com.programmingtechie.productservice.service;

import com.programmingtechie.productservice.dto.ProductRequest;
import com.programmingtechie.productservice.dto.ProductResponse;
import com.programmingtechie.productservice.model.Product;
import com.programmingtechie.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
// Marks this class as a Spring service component.
// Spring will detect and manage it in the application context.

@RequiredArgsConstructor
// Lombok: creates a constructor with required (final) fields.
// Here it injects ProductRepository automatically.

@Slf4j
// Lombok: provides a logger (log) for logging messages.

public class ProductService {

    private final ProductRepository productRepository;
    // Repository used to interact with the product database table.

    public void createProduct(ProductRequest productRequest) {
        // Method to create and save a new product.
        // Takes ProductRequest DTO as input.

        Product product = Product.builder()
                // Uses Lombok builder pattern to create a Product entity.
                .name(productRequest.getName())
                // Sets product name from the request DTO.
                .description(productRequest.getDescription())
                // Sets product description.
                .price(productRequest.getPrice())
                // Sets product price.
                .build();
                // Builds and returns Product object.

        productRepository.save(product);
        // Saves the Product entity into the database.

        log.info("Product {} is saved", product.getId());
        // Logs a message with the product ID once it’s saved.
    }

    public List<ProductResponse> getAllProducts() {
        // Method to retrieve all products from the database.

        List<Product> products = productRepository.findAll();
        // Fetches all Product records from the database.

        return products.stream().map(this::mapToProductResponse).toList();
        // Converts the List<Product> into List<ProductResponse> DTOs
        // using mapToProductResponse method.
    }

    private ProductResponse mapToProductResponse(Product product) {
        // Helper method to convert a Product entity into a ProductResponse DTO.

        return ProductResponse.builder()
                .id(product.getId())
                // Sets ID in the response DTO.
                .name(product.getName())
                // Sets product name.
                .description(product.getDescription())
                // Sets description.
                .price(product.getPrice())
                // Sets price.
                .build();
                // Builds and returns the ProductResponse object.
    }
}
