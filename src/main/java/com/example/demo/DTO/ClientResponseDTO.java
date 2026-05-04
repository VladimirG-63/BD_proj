package com.example.demo.DTO;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import java.util.List;

@Data
@JsonPropertyOrder({"id", "name", "surname", "email", "phone", "orders"})
public class ClientResponseDTO {
    private int id;
    private String name;
    private String surname;
    private String email;
    private String phone;
    private List<OrderResponseDTO> orders;
}