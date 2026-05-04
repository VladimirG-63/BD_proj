package com.example.demo.DTO;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class OrderResponseDTO {
    private int id;
    private LocalDateTime createdAt;
    private String status;
    private ClientResponseDTO client;
    private List<OrderItemResponseDTO> items;
}