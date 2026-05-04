package com.example.demo.controller;

import com.example.demo.DTO.EmployeeRequestDTO;
import com.example.demo.DTO.EmployeeResponseDTO;
import com.example.demo.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Tag(name = "Employees", description = "Управление сотрудниками")
@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Operation(summary = "Создать сотрудника")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Сотрудник успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных")
    })
    @PostMapping
    public EmployeeResponseDTO createEmployee(@Valid @RequestBody EmployeeRequestDTO dto) {
        return employeeService.addEmployee(dto);
    }

    @Operation(summary = "Получить список сотрудников")
    @ApiResponse(responseCode = "200", description = "Список сотрудников")
    @GetMapping
    public Page<EmployeeResponseDTO> getAllEmployees(
            @Parameter(description = "Фильтр по имени") @RequestParam(required = false) String name,
            @Parameter(description = "Фильтр по роли") @RequestParam(required = false) String role,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return employeeService.getAll(name, role, pageable);
    }

    @Operation(summary = "Получить сотрудника по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Сотрудник найден"),
            @ApiResponse(responseCode = "404", description = "Сотрудник не найден")
    })
    @GetMapping("/{id}")
    public EmployeeResponseDTO getEmployeeById(
            @Parameter(description = "ID сотрудника") @PathVariable("id") int id) {
        return employeeService.getById(id);
    }

    @Operation(summary = "Обновить данные сотрудника")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Данные обновлены"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "404", description = "Сотрудник не найден")
    })
    @PutMapping("/{id}")
    public EmployeeResponseDTO updateEmployee(
            @Parameter(description = "ID сотрудника") @PathVariable("id") int id,
            @Valid @RequestBody EmployeeRequestDTO dto) {
        return employeeService.update(id, dto);
    }

    @Operation(summary = "Удалить сотрудника")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Сотрудник удалён"),
            @ApiResponse(responseCode = "404", description = "Сотрудник не найден")
    })
    @DeleteMapping("/{id}")
    public void deleteEmployee(
            @Parameter(description = "ID сотрудника") @PathVariable("id") int id) {
        employeeService.delete(id);
    }
}