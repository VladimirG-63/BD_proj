package com.example.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductRequestDTO {
    @NotBlank(message = "Название обязательно")
    private String name;
    private String description;
    @NotNull(message = "Цена обязательна")
    private Double price;
}