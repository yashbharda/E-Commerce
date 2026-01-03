package com.e_commerce.Service.ServiceImpl;

import com.e_commerce.DTO.ProductDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.Product;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.ProductRepository;
import com.e_commerce.Repository.UserRepository;
import com.e_commerce.Service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ModelMapper mapper;

    // Add Product (with role check)
    @Override
    public MessageResponse saveProduct(ProductDTO productDTO, User currentSeller) {

        String email = currentSeller.getEmail();
        User seller = userRepo.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Seller not found."));

        // Check role
        String role = seller.getRole().getRoleName();
        if (!(role.equalsIgnoreCase("ROLE_ADMIN") || role.equalsIgnoreCase("ROLE_SELLER"))) {
            throw new RuntimeException("Only Admin or Seller can add products");
        }

//        // User existence check
//        User seller = userRepo.findById(currentSeller.getId())
//                .orElseThrow(() -> new RuntimeException("Seller not found with id: " + currentSeller.getId()));

        // Map DTO -> Entity
        Product product = mapper.map(productDTO, Product.class);
        product.setSeller(seller);

        // Save and map back to DTO
        Product saved = productRepo.save(product);
        mapper.map(saved, ProductDTO.class);
        return new MessageResponse(true, HttpStatus.OK,"Product Added");
    }

    @Override
    public ListResponse getAllProducts() {
        List<Product> products = productRepo.findAll();
        List<ProductDTO> productDTOList = new ArrayList<>();
        for (Product product : products) {
            productDTOList.add(mapper.map(product, ProductDTO.class));
        }
        if(productDTOList.isEmpty()){
            return new ListResponse(true, HttpStatus.OK, Collections.emptyList());
        }
        return new ListResponse(true, HttpStatus.OK,productDTOList);
    }

    @Override
    public DataResponse getProductById(Long id) {
        Product product = productRepo.findById(id).orElseThrow(()->new RuntimeException("Product Not Found"));
        return new DataResponse(true, HttpStatus.OK, product);
    }

    @Override
    public MessageResponse updateProductById(Long id, ProductDTO productDTO,User currentSeller) {

        String email = currentSeller.getEmail();
        User seller = userRepo.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Seller not found."));

        // Product exists check
        Product existingProduct = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product Not Found"));

        // Role check (only ADMIN or SELLER)
        String role = seller.getRole().getRoleName();
        if (!(role.equalsIgnoreCase("ROLE_ADMIN") || role.equalsIgnoreCase("ROLE_SELLER"))) {
            throw new RuntimeException("Only Admin or Seller can update product");
        }

        // SELLER can update only own product
        if (role.equalsIgnoreCase("ROLE_SELLER")) {
            if (existingProduct.getSeller() == null ||
                    !existingProduct.getSeller().getId().equals(seller.getId())) {
                throw new RuntimeException("You can only update your own products");
            }
        }

        if (!existingProduct.getSeller().getId().equals(currentSeller.getId())) {
            throw new RuntimeException("Access denied !! You can only update your own products.");
        }

        // Safe update using DTO
        existingProduct.setName(productDTO.getName());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setStock(productDTO.getStock());
        productRepo.save(existingProduct);
        return new MessageResponse(true, HttpStatus.OK,"Product updated successfully");
    }

    @Override
    public MessageResponse deleteProductById(Long id, User currentSeller) {

        String email = currentSeller.getEmail();
        User seller = userRepo.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("Seller not found."));

        // Product exists check
        Product product = productRepo.findById(id).orElseThrow(()->new RuntimeException("Product not found"));

        //  Role check
        String role = seller.getRole().getRoleName();
        if (!(role.equalsIgnoreCase("ROLE_ADMIN") || role.equalsIgnoreCase("ROLE_SELLER"))) {
            throw new RuntimeException("Only Admin or Seller can delete product");
        }

        // SELLER own product check
        if (role.equalsIgnoreCase("ROLE_SELLER")) {
            if (product.getSeller() == null ||
                    !product.getSeller().getId().equals(seller.getId())) {
                throw new RuntimeException("You can only delete your own products");
            }
        }

        // Delete
        productRepo.deleteById(id);
        return new MessageResponse(true, HttpStatus.OK,"Product delete successfully");
    }

}
