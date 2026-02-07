package com.retailedge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailedge.dto.request.OrderItemRequestDTO;
import com.retailedge.dto.request.OrderRequestDTO;
import com.retailedge.dto.request.UpdateOrderStatusRequestDTO;
import com.retailedge.dto.response.OrderResponseDTO;
import com.retailedge.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "test@example.com")
    public void testPlaceOrder() throws Exception {
        OrderRequestDTO request = new OrderRequestDTO();
        OrderItemRequestDTO itemFunc = new OrderItemRequestDTO();
        itemFunc.setProductId(UUID.randomUUID().toString());
        itemFunc.setQuantity(2);
        request.setItems(Collections.singletonList(itemFunc));

        OrderResponseDTO response = new OrderResponseDTO();
        response.setId(UUID.randomUUID());
        response.setTotal(new BigDecimal("100.00"));

        when(orderService.placeOrder(any(OrderRequestDTO.class), eq("test@example.com"))).thenReturn(response);

        mockMvc.perform(post("/api/orders/place")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGetAllOrders() throws Exception {
        OrderResponseDTO order = new OrderResponseDTO();
        List<OrderResponseDTO> orders = Arrays.asList(order);

        when(orderService.getAllOrders()).thenReturn(orders);

        mockMvc.perform(get("/api/orders")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "test@example.com")
    public void testGetMyOrders() throws Exception {
        OrderResponseDTO order = new OrderResponseDTO();
        List<OrderResponseDTO> orders = Arrays.asList(order);

        when(orderService.getMyOrders("test@example.com")).thenReturn(orders);

        mockMvc.perform(get("/api/orders/my-orders")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testUpdateOrderStatus() throws Exception {
        UUID orderId = UUID.randomUUID();
        UpdateOrderStatusRequestDTO request = new UpdateOrderStatusRequestDTO();
        request.setStatus("SHIPPED");

        OrderResponseDTO response = new OrderResponseDTO();
        response.setId(orderId);
        response.setStatus("SHIPPED");

        when(orderService.updateOrderStatus(eq(orderId), any(String.class))).thenReturn(response);

        mockMvc.perform(put("/api/orders/{id}/status", orderId)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
    }
}
