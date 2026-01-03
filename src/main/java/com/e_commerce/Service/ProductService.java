package com.e_commerce.Service;

import com.e_commerce.DTO.ProductDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.Product;
import com.e_commerce.Entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    MessageResponse saveProduct(ProductDTO product, User currentSeller);

    // READ ALL
    ListResponse getAllProducts();

    // READ ONE
    DataResponse getProductById(Long id);

    // UPDATE
    MessageResponse updateProductById(Long id, ProductDTO productDTO,User currentSeller);

    // DELETE
    MessageResponse deleteProductById(Long id,  User currentSeller);
}
