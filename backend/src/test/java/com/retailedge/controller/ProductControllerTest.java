package com.retailedge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailedge.dto.request.ProductRequestDTO;
import com.retailedge.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    public void testGetAllProducts() throws Exception {
        ProductRequestDTO product = new ProductRequestDTO();
        product.setId("P001");
        product.setName("Test Product");
        List<ProductRequestDTO> products = Arrays.asList(product);

        when(productService.getAllProducts(null, null)).thenReturn(products);

        mockMvc.perform(get("/api/products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }

    @Test
    @WithMockUser
    public void testGetProductById() throws Exception {
        String id = "P001";
        ProductRequestDTO product = new ProductRequestDTO();
        product.setId(id);
        product.setName("Test Product");

        when(productService.getProductById(id)).thenReturn(product);

        mockMvc.perform(get("/api/products/{id}", id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testCreateProduct() throws Exception {
        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("New Product");
        request.setCategory("Electronics");
        request.setPrice(new BigDecimal("199.99"));

        ProductRequestDTO response = new ProductRequestDTO();
        response.setId("P001");
        response.setName("New Product");

        when(productService.createProduct(any(ProductRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Product"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testUpdateProduct() throws Exception {
        String id = "P001";
        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("Updated Product");
        request.setCategory("Electronics");

        ProductRequestDTO response = new ProductRequestDTO();
        response.setId(id);
        response.setName("Updated Product");

        when(productService.updateProduct(eq(id), any(ProductRequestDTO.class))).thenReturn(response);

        mockMvc.perform(put("/api/products/{id}", id)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testDeleteProduct() throws Exception {
        String id = "P001";

        doNothing().when(productService).deleteProduct(id);

        mockMvc.perform(delete("/api/products/{id}", id)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }
}
