package com.example.demo.controller;

import com.example.demo.DTO.ClientRequestDTO;
import com.example.demo.DTO.ClientResponseDTO;
import com.example.demo.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Tag(name = "Clients", description = "Управление клиентами")
@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @Autowired
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @Operation(summary = "Создать клиента")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Клиент успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponseDTO create(@Valid @RequestBody ClientRequestDTO dto) {
        return clientService.addClient(dto);
    }

    @Operation(summary = "Получить список клиентов")
    @ApiResponse(responseCode = "200", description = "Список клиентов")
    @GetMapping
    public Page<ClientResponseDTO> getAll(
            @Parameter(description = "Фильтр по имени") @RequestParam(required = false) String name,
            @Parameter(description = "Фильтр по фамилии") @RequestParam(required = false) String surname,
            @Parameter(description = "Фильтр по email") @RequestParam(required = false) String email,
            @Parameter(description = "Фильтр по телефону") @RequestParam(required = false) String phone,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {

        return clientService.getAll(name, surname, email, phone, pageable);
    }

    @Operation(summary = "Получить клиента по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Клиент найден"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @GetMapping("/{id}")
    public ClientResponseDTO getById(
            @Parameter(description = "ID клиента") @PathVariable int id) {
        return clientService.getById(id);
    }

    @Operation(summary = "Обновить данные клиента")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Данные обновлены"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @PutMapping("/{id}")
    public ClientResponseDTO update(
            @Parameter(description = "ID клиента") @PathVariable int id,
            @Valid @RequestBody ClientRequestDTO dto) {
        return clientService.update(id, dto);
    }

    @Operation(summary = "Удалить клиента")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Клиент удалён"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "ID клиента") @PathVariable int id) {
        clientService.delete(id);
    }
}