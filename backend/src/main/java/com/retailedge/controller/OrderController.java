package com.retailedge.controller;

import com.retailedge.dto.request.OrderRequestDTO;
import com.retailedge.dto.request.UpdateOrderStatusRequestDTO;
import com.retailedge.dto.response.OrderResponseDTO;
import com.retailedge.service.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order Management and Processing")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    @Operation(summary = "Place Order", description = "Place a new order for the authenticated user")
    @PostMapping("/place")
    public ResponseEntity<OrderResponseDTO> placeOrder(
            @Valid @RequestBody OrderRequestDTO orderRequestDTO,
            Authentication authentication) {
        String userEmail = authentication.getName();
        logger.info("POST /api/orders/place - Placing order for user: {} with {} items",
                userEmail, orderRequestDTO.getItems().size());
        try {
            OrderResponseDTO order = orderService.placeOrder(orderRequestDTO, userEmail);
            logger.info("Order placed successfully - Order ID: {}, User: {}, Total: {}",
                    order.getId(), userEmail, order.getTotal());
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (Exception e) {
            logger.error("Error placing order for user: {} with {} items",
                    userEmail, orderRequestDTO.getItems().size(), e);
            throw e;
        }
    }

    @Operation(summary = "Get All Orders", description = "Retrieve all orders (Admin only)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        logger.info("GET /api/orders - Fetching all orders");
        try {
            List<OrderResponseDTO> orders = orderService.getAllOrders();
            logger.debug("Retrieved {} orders", orders.size());
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error fetching all orders", e);
            throw e;
        }
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(Authentication authentication) {
        String userEmail = authentication.getName();
        logger.info("GET /api/orders/my-orders - Fetching orders for user: {}", userEmail);
        try {
            List<OrderResponseDTO> orders = orderService.getMyOrders(userEmail);
            logger.debug("Retrieved {} orders for user: {}", orders.size(), userEmail);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error fetching orders for user: {}", userEmail, e);
            throw e;
        }
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderStatusRequestDTO request) {
        logger.info("PUT /api/orders/{}/status - Updating order status to: {}", id, request.getStatus());
        try {
            OrderResponseDTO order = orderService.updateOrderStatus(id, request.getStatus());
            logger.info("Order status updated successfully - Order ID: {}, New Status: {}",
                    id, order.getStatus());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            logger.error("Error updating order status - Order ID: {}, Status: {}", id, request.getStatus(), e);
            throw e;
        }
    }
}
