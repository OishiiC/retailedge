package com.retailedge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemResponseDTO {
    private String productId;
    private String productName;
    private Integer stock;
    private Integer lowStockThreshold;
}
