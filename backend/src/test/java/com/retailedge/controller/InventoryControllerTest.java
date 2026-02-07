package com.retailedge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailedge.dto.request.UpdateThresholdRequestDTO;
import com.retailedge.dto.response.InventoryItemResponseDTO;
import com.retailedge.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
public class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGetInventory() throws Exception {
        InventoryItemResponseDTO item = new InventoryItemResponseDTO();
        // Assuming setters or fields exist based on use case, simple mock
        List<InventoryItemResponseDTO> list = Arrays.asList(item);

        when(inventoryService.getInventory()).thenReturn(list);

        mockMvc.perform(get("/api/inventory")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testUpdateLowStockThreshold() throws Exception {
        String productId = "P001";
        UpdateThresholdRequestDTO request = new UpdateThresholdRequestDTO();
        request.setThreshold(10);

        InventoryItemResponseDTO item = new InventoryItemResponseDTO();

        when(inventoryService.updateLowStockThreshold(eq(productId), any(Integer.class))).thenReturn(item);

        mockMvc.perform(put("/api/inventory/{productId}/threshold", productId)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
