package com.example.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequestDTO {
    @NotBlank(message = "Статус обязателен")
    private String status;
    @NotNull(message = "ID клиента обязателен")
    private Integer clientId;
}