package com.example.demo.controller;

import com.example.demo.DTO.ProductRequestDTO;
import com.example.demo.DTO.ProductResponseDTO;
import com.example.demo.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    ProductService productService;

    @InjectMocks
    ProductController controller;

    @Test
    @DisplayName("GET /products/{id} возвращает DTO товара, если он существует")
    void getById_ProductExists_ReturnsProduct() {
        int productId = 1;
        ProductResponseDTO expectedProduct = new ProductResponseDTO();
        expectedProduct.setId(productId);
        expectedProduct.setName("Тестовый товар");
        expectedProduct.setPrice(150.0);
        doReturn(expectedProduct).when(this.productService).getById(productId);

        var result = this.controller.getById(productId);
        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals("Тестовый товар", result.getName());
        assertEquals(150.0, result.getPrice().doubleValue());
        verify(this.productService).getById(productId);
        verifyNoMoreInteractions(this.productService);
    }

    @Test
    @DisplayName("POST /products с валидными данными успешно создает товар")
    void create_PayloadIsValid_ReturnsCreatedProduct() {
        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("Новый товар");
        requestDTO.setPrice(999.0);
        ProductResponseDTO responseDTO = new ProductResponseDTO();
        responseDTO.setId(10);
        responseDTO.setName("Новый товар");
        responseDTO.setPrice(999.0);
        doReturn(responseDTO).when(this.productService).add(requestDTO);
        var result = this.controller.create(requestDTO);
        assertNotNull(result);
        assertEquals(10, result.getId());
        assertEquals("Новый товар", result.getName());

        verify(this.productService).add(requestDTO);
        verifyNoMoreInteractions(this.productService);
    }
}