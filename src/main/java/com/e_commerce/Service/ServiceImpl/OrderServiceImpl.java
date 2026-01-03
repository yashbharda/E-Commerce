package com.e_commerce.Service.ServiceImpl;

import com.e_commerce.DTO.OrderDTO;
import com.e_commerce.DTO.OrderItemDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.Order;
import com.e_commerce.Entity.OrderItem;
import com.e_commerce.Entity.Product;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.OrderRepository;
import com.e_commerce.Repository.ProductRepository;
import com.e_commerce.Repository.UserRepository;
import com.e_commerce.Service.OrderService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private ModelMapper mapper;



    // Order Place

    @Override
    @Transactional
    public MessageResponse saveOrder(OrderDTO orderDTO, User authenticationUser) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepo.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));

        // Login check
        if (currentUser == null) {
            throw new RuntimeException("You must log in first to place an order.");
        }

        // Fetch user from DB
        User dbUser = userRepo.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();
        order.setUser(dbUser);
        order.setStatus(orderDTO.getStatus());
        order.setOrderDate(LocalDateTime.now());

        // Order items + stock check
        List<OrderItem> items = new ArrayList<>();
        double total = 0;

        for (OrderItemDTO dto : orderDTO.getItems()) {

            Product product = productRepo.findById(dto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product Not Found"));

            if (dto.getQuantity() > product.getStock()) {
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            product.setStock(product.getStock() - dto.getQuantity());
            productRepo.save(product);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(dto.getQuantity());
            item.setPrice(product.getPrice());

            total += product.getPrice().doubleValue() * dto.getQuantity();
            items.add(item);
        }

        order.setItems(items);
        order.setTotal(total);

        orderRepo.save(order);
        return new MessageResponse(true, HttpStatus.OK,"Order Placed");

    }


    // All Order Get
    @Override
    public ListResponse getAllOrders(User authenticationUser) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepo.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));


        // Login check
        if (currentUser == null) {
            throw new RuntimeException("Please login first");
        }

        // Role check (only ADMIN)
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName())) {
            throw new RuntimeException("Only admin can access all orders");
        }

        // Fetch all orders
        List<Order> orders = orderRepo.findAll();
        List<OrderDTO> orderDTOS = new ArrayList<>();

        for (Order order : orders) {

            OrderDTO orderDTO = new OrderDTO();
            orderDTO.setId(order.getId());
            orderDTO.setOrderDate(order.getOrderDate());
            orderDTO.setStatus(order.getStatus());
            orderDTO.setTotal(order.getTotal());

            if (order.getUser() != null) {
                orderDTO.setUserId(order.getUser().getId());
            }

            List<OrderItemDTO> itemDTOS = new ArrayList<>();
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    if (item.getProduct() != null) {
                        itemDTO.setProductId(item.getProduct().getId());
                    }
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setPrice(item.getPrice());
                    itemDTOS.add(itemDTO);
                }
            }

            orderDTO.setItems(itemDTOS);
            orderDTOS.add(orderDTO);
        }

        return new ListResponse(true, HttpStatus.OK, orderDTOS);
    }


    @Override
    public DataResponse getOrderById(Long id, User authenticationUser) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepo.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));


        // Login check
        if (currentUser == null) {
            throw new RuntimeException("Please login first");
        }

        // Order exists check
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order Not Found"));

        // Authorization
        // ADMIN can view any order
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName())) {

            // User can view only own order
            if (order.getUser() == null ||
                    !order.getUser().getId().equals(currentUser.getId())) {
                throw new RuntimeException("You are not allowed to view this order");
            }
        }

        // Entity → DTO mapping
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setId(order.getId());
        orderDTO.setOrderDate(order.getOrderDate());
        orderDTO.setStatus(order.getStatus());
        orderDTO.setTotal(order.getTotal());

        if (order.getUser() != null) {
            orderDTO.setUserId(order.getUser().getId());
        }

        List<OrderItemDTO> itemDTOS = new ArrayList<>();
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                OrderItemDTO itemDTO = new OrderItemDTO();
                if (item.getProduct() != null) {
                    itemDTO.setProductId(item.getProduct().getId());
                }
                itemDTO.setQuantity(item.getQuantity());
                itemDTO.setPrice(item.getPrice());
                itemDTOS.add(itemDTO);
            }
        }

        orderDTO.setItems(itemDTOS);
        return new DataResponse(true, HttpStatus.OK, orderDTO);
    }


    @Override
    public MessageResponse deleteOrderById(Long orderId, User authenticationUser) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepo.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));

        // Login check
        if (currentUser == null) {
            throw new RuntimeException("Please login first");
        }

        // Order exist check
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Authorization check
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName());
        boolean isOwner = order.getUser() != null &&
                order.getUser().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new RuntimeException("You are not allowed to delete this order");
        }

        // Delete order
        orderRepo.delete(order);
        return new MessageResponse(true, HttpStatus.OK,"Order delete successfully");
    }

    @Override
    public MessageResponse updateOrderStatus(Long id, OrderDTO dto, User authenticationUser) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepo.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));


        // Login check
        if (currentUser == null) {
            throw new RuntimeException("Please login first");
        }

        // Role check (ADMIN only)
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName())) {
            throw new RuntimeException("Only admin can update orders");
        }

        // Order exists check
        Order order=orderRepo.findById(id).orElseThrow(()-> new RuntimeException("Order not found"));

        // Status validation
        if (dto.getStatus() == null || dto.getStatus().isBlank()) {
            throw new RuntimeException("Order status cannot be empty");
        }

        // Update order
        order.setStatus(dto.getStatus());
        orderRepo.save(order);

        return new MessageResponse(true, HttpStatus.OK,"Order updated");
    }

    @Override
    public ListResponse getOrdersByUserId(User authenticationUser) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepo.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));


        // Login check
        if (currentUser == null) {
            throw new RuntimeException("Please login first");
        }

        // Fetch orders
        List<Order> orders = orderRepo.findOrdersByUserId(currentUser.getId());

        if(orders.isEmpty()){
            throw new RuntimeException("Order not found");
        }

        List<OrderDTO> orderDTOList = new ArrayList<>();
        for (Order order : orders) {
            OrderDTO orderDTO = mapper.map(order, OrderDTO.class);
            orderDTOList.add(orderDTO);
        }

        return new ListResponse(true, HttpStatus.OK,orderDTOList);
    }
}
