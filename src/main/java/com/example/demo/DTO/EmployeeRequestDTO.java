package com.example.demo.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmployeeRequestDTO {
    @NotBlank(message = "Имя обязательно")
    private String name;
    @NotBlank(message = "Фамилия обязательна")
    private String surname;
    @NotBlank(message = "Email обязателен")
    @Email(message = "Неверный формат email")
    private String email;
    @NotBlank(message = "Пароль обязателен")
    private String password;
    @NotBlank(message = "Роль обязательна")
    private String role;
}