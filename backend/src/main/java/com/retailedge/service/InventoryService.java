package com.retailedge.service;

import com.retailedge.dto.response.InventoryItemResponseDTO;
import java.util.List;

public interface InventoryService {
    List<InventoryItemResponseDTO> getInventory();

    InventoryItemResponseDTO updateLowStockThreshold(String productId, Integer threshold);
}
