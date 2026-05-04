package com.example.demo.DTO;

import lombok.Data;

@Data
public class ProductResponseDTO {
    private int id;
    private String name;
    private String description;
    private Double price;
}