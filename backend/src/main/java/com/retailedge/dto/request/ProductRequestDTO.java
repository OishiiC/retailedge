package com.retailedge.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDTO {

    @Schema(description = "Unique identifier of the product", accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @Schema(description = "Name of the product", example = "Smartphone X")
    @NotBlank(message = "Product name is required")
    private String name;

    @Schema(description = "Product category", example = "Electronics")
    @NotBlank(message = "Category is required")
    private String category;

    @Schema(description = "Price of the product", example = "999.99")
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    @Schema(description = "Current stock quantity", example = "50")
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    @Schema(description = "URL of the product image", example = "http://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "Threshold for low stock warning", example = "10")
    @NotNull(message = "Low stock threshold is required")
    @Min(value = 0, message = "Low stock threshold cannot be negative")
    private Integer lowStockThreshold;
}