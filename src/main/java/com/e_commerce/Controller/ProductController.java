package com.e_commerce.Controller;

import com.e_commerce.DTO.ProductDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.Product;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.UserRepository;
import com.e_commerce.Service.ServiceImpl.ProductServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductServiceImpl productService;

    @Autowired
    private UserRepository userRepo;

    // Helper to get logged-in user from JWT
//    private User getLoggedInUser() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String email = authentication.getName();
//        return userRepo.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
//    }

    // Only ADMIN or SELLER can add product
    @PreAuthorize("hasRole('ROLE_SELLER')")
    @PostMapping("/add")
    public ResponseEntity<MessageResponse> addProduct(@RequestBody ProductDTO productDTO,
                                                      @AuthenticationPrincipal User currentSeller) {
        return new ResponseEntity<>(productService.saveProduct(productDTO,currentSeller),HttpStatus.OK);
    }

    //  Anyone (User/Admin) can view all products
    @GetMapping("/get")
    public ResponseEntity<ListResponse> getAllProduct() {
        return new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);
    }

    //  Only ADMIN or SELLER can update product
    @PreAuthorize("hasRole('ROLE_SELLER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<MessageResponse> updateById(@PathVariable Long id, @RequestBody ProductDTO product,
                                                      @AuthenticationPrincipal User currentSeller) {
        return new ResponseEntity<>(productService.updateProductById(id,product,currentSeller),HttpStatus.OK);
    }

    // Only ADMIN or SELLER can delete product
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ROLE_SELLER')")
    public ResponseEntity<MessageResponse> deleteProductById(@PathVariable Long id,
                                                             @AuthenticationPrincipal User currentSeller) {
        return new ResponseEntity<>(productService.deleteProductById(id,currentSeller),HttpStatus.OK);
    }

    //  Anyone can view product by ID
    @GetMapping("/get/{id}")
    public ResponseEntity<DataResponse> getProductById(@PathVariable Long id) {
        return new ResponseEntity<>(productService.getProductById(id),HttpStatus.OK);
    }
}
