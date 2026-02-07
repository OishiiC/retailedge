package com.retailedge.controller;

import com.retailedge.dto.request.ProductRequestDTO;
import com.retailedge.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product Management APIs")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    @Operation(summary = "Get all products", description = "Retrieve a list of all products with optional filtering")
    @GetMapping
    public ResponseEntity<List<ProductRequestDTO>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category) {
        logger.info("GET /api/products - Fetching all products - search: {}, category: {}", search, category);
        try {
            List<ProductRequestDTO> products = productService.getAllProducts(search, category);
            logger.debug("Retrieved {} products", products.size());
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error fetching products - search: {}, category: {}", search, category, e);
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductRequestDTO> getProductById(@PathVariable String id) {
        logger.info("GET /api/products/{} - Fetching product by ID", id);
        try {
            ProductRequestDTO product = productService.getProductById(id);
            logger.debug("Product retrieved - Name: {}", product.getName());
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            logger.error("Error fetching product - ID: {}", id, e);
            throw e;
        }
    }

    @Operation(summary = "Create product", description = "Create a new product (Admin only)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductRequestDTO> createProduct(@Valid @RequestBody ProductRequestDTO productDTO) {
        logger.info("POST /api/products - Creating new product - Name: {}, Category: {}, Price: {}",
                productDTO.getName(), productDTO.getCategory(), productDTO.getPrice());
        try {
            ProductRequestDTO createdProduct = productService.createProduct(productDTO);
            logger.info("Product created successfully - ID: {}, Name: {}", createdProduct.getId(),
                    createdProduct.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        } catch (Exception e) {
            logger.error("Error creating product - Name: {}", productDTO.getName(), e);
            throw e;
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductRequestDTO> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequestDTO productDTO) {
        logger.info("PUT /api/products/{} - Updating product - Name: {}, Category: {}",
                id, productDTO.getName(), productDTO.getCategory());
        try {
            ProductRequestDTO updatedProduct = productService.updateProduct(id, productDTO);
            logger.info("Product updated successfully - ID: {}, Name: {}", id, updatedProduct.getName());
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            logger.error("Error updating product - ID: {}", id, e);
            throw e;
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        logger.info("DELETE /api/products/{} - Deleting product", id);
        try {
            productService.deleteProduct(id);
            logger.info("Product deleted successfully - ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error deleting product - ID: {}", id, e);
            throw e;
        }
    }
}
