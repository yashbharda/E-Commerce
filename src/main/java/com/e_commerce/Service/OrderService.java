package com.e_commerce.Service;

import com.e_commerce.DTO.OrderDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.User;

public interface OrderService {

    MessageResponse saveOrder(OrderDTO orderDTO, User authenticationUser); // Insert order with items and user

    ListResponse getAllOrders(User authenticationUser); // Get all orders

    DataResponse getOrderById(Long id, User authenticationUser); // Get order by ID

    MessageResponse deleteOrderById(Long orderId, User authenticationUser); // Delete order

    MessageResponse updateOrderStatus(Long id, OrderDTO order, User authenticationUser); // Optional: update only status

    ListResponse getOrdersByUserId(User authenticationUser);

}
