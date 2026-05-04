package com.example.demo.DTO;

import lombok.Data;

@Data
public class OrderItemRequestDTO {
    private int productId;
    private int quantity;
}