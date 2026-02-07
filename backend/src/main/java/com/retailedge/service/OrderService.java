package com.retailedge.service;

import com.retailedge.dto.request.OrderRequestDTO;
import com.retailedge.dto.response.OrderResponseDTO;
import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO, String userEmail);

    List<OrderResponseDTO> getAllOrders();

    List<OrderResponseDTO> getMyOrders(String userEmail);

    OrderResponseDTO updateOrderStatus(UUID orderId, String status);
}
