package com.example.demo.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClientRequestDTO {
    @NotBlank(message = "Имя обязательно")
    private String name;
    @NotBlank(message = "Фамилия обязательна")
    private String surname;
    @NotBlank(message = "Email обязателен")
    @Email(message = "Неверный формат email")
    private String email;
    @NotBlank(message = "Телефон обязателен")
    private String phone;
}