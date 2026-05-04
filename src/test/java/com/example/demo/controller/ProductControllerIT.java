package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc(printOnlyOnFailure = false)
class ProductControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ProductRepository productRepository;
    @AfterEach
    void tearDown() {
        this.productRepository.deleteAll();
    }

    @Test
    @DisplayName("Интеграционный: GET /products/{id} возвращает JSON товара")
    void getById_ProductExists_ReturnsValidResponse() throws Exception {
        Product product = new Product();
        product.setName("Интеграционный товар");
        product.setPrice(500.0);
        product = this.productRepository.save(product);
        var requestBuilder = get("/products/" + product.getId());
        this.mockMvc.perform(requestBuilder)
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").value(product.getId()),
                        jsonPath("$.name").value("Интеграционный товар"),
                        jsonPath("$.price").value(500.0)
                );
    }

    @Test
    @DisplayName("Интеграционный: POST /products с валидным JSON создает запись в БД")
    void create_PayloadIsValid_ReturnsValidResponse() throws Exception {
        var requestBuilder = post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Ноутбук",
                            "description": "Мощный игровой",
                            "price": 150000.0
                        }
                        """);
        this.mockMvc.perform(requestBuilder)
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        jsonPath("$.id").exists(),
                        jsonPath("$.name").value("Ноутбук"),
                        jsonPath("$.price").value(150000.0)
                );
        assertEquals(1, this.productRepository.count());
        Product savedProduct = this.productRepository.findAll().get(0);
        assertNotNull(savedProduct.getId());
        assertEquals("Ноутбук", savedProduct.getName());
        assertEquals("Мощный игровой", savedProduct.getDescription());
    }

    @Test
    @DisplayName("Интеграционный: POST /products с невалидным JSON возвращает 400 Bad Request")
    void create_PayloadIsInvalid_ReturnsBadRequest() throws Exception {
        var requestBuilder = post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "",
                            "price": null
                        }
                        """);
        this.mockMvc.perform(requestBuilder)
                .andExpectAll(
                        status().isBadRequest()
                );
        assertEquals(0, this.productRepository.count());
    }
}