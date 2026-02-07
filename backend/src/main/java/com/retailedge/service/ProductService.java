package com.retailedge.service;

import com.retailedge.dto.request.ProductRequestDTO;
import java.util.List;

public interface ProductService {
    List<ProductRequestDTO> getAllProducts(String search, String category);

    ProductRequestDTO getProductById(String id);

    ProductRequestDTO createProduct(ProductRequestDTO productDTO);

    ProductRequestDTO updateProduct(String id, ProductRequestDTO productDTO);

    void deleteProduct(String id);
}
