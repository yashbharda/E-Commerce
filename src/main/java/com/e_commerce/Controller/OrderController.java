package com.e_commerce.Controller;

import com.e_commerce.DTO.OrderDTO;
import com.e_commerce.DTO.OrderItemDTO;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.Order;
import com.e_commerce.Entity.OrderItem;
import com.e_commerce.Entity.User;
import com.e_commerce.Service.OrderService;
import com.e_commerce.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ModelMapper mapper;

    @PreAuthorize("hasRole('ROLE_USER')")
    @PostMapping("/order/add")
    public ResponseEntity<MessageResponse> placeOrder(@RequestBody OrderDTO orderDTO,
                                                      @AuthenticationPrincipal User authenticationUser) {
        return new ResponseEntity<>(orderService.saveOrder(orderDTO, authenticationUser), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @GetMapping("/all")
    public ResponseEntity<ListResponse> getAllOrders(@AuthenticationPrincipal User authenticationUser) {
        return new ResponseEntity<>(orderService.getAllOrders(authenticationUser),HttpStatus.OK);
    }


    @PreAuthorize("hasRole('ROLE_USER')")
    @GetMapping("/order/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id, @AuthenticationPrincipal User authenticationUser) {
        return new ResponseEntity<>(orderService.getOrderById(id,authenticationUser),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @PutMapping("/order/update/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable Long id, @RequestBody OrderDTO order,
                                         @AuthenticationPrincipal User authenticationUser){
        return new ResponseEntity<>(orderService.updateOrderStatus(id,order,authenticationUser),HttpStatus.OK);
    }


    // Only User can see own Order
    @PreAuthorize("hasRole('ROLE_USER')")
    @GetMapping("/my")
    public ResponseEntity<?> getMyOrders(@AuthenticationPrincipal User authenticationUser) {
       return new ResponseEntity<>(orderService.getOrdersByUserId(authenticationUser),HttpStatus.OK);
    }


    // Delete A Order
    @PreAuthorize("hasRole('ROLE_USER')")
    @DeleteMapping("/order/del/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id, @AuthenticationPrincipal User authenticationUser){
        return new ResponseEntity<>(orderService.deleteOrderById(id,authenticationUser),HttpStatus.OK);
    }
}
