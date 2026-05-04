package com.example.demo.DTO;

import lombok.Data;

@Data
public class OrderItemResponseDTO {
    private int productId;
    private String productName;
    private Double price;
    private int quantity;
}