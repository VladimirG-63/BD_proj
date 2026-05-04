package com.example.demo.controller;

import com.example.demo.DTO.OrderItemRequestDTO;
import com.example.demo.DTO.OrderRequestDTO;
import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Orders", description = "Управление заказами и позициями заказов")
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Создать заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заказ создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO create(@Valid @RequestBody OrderRequestDTO dto) {
        return orderService.addOrder(dto);
    }

    @Operation(summary = "Получить список заказов")
    @ApiResponse(responseCode = "200", description = "Список заказов")
    @GetMapping
    public Page<OrderResponseDTO> getAll(
            @Parameter(description = "Фильтр по статусу") @RequestParam(required = false) String status,
            @Parameter(description = "Фильтр по дате (ISO 8601)") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @Parameter(description = "Фильтр по ID товара") @RequestParam(required = false) Integer productId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return orderService.getAll(status, date, productId, pageable);
    }

    @Operation(summary = "Получить заказ по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ найден"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден")
    })
    @GetMapping("/{id}")
    public OrderResponseDTO getById(
            @Parameter(description = "ID заказа") @PathVariable int id) {
        return orderService.getById(id);
    }

    @Operation(summary = "Добавить позиции в заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Позиции добавлены"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден")
    })
    @PostMapping("/{id}/items")
    public OrderResponseDTO addItems(
            @Parameter(description = "ID заказа") @PathVariable int id,
            @Valid @RequestBody List<OrderItemRequestDTO> items) {
        return orderService.addItemsToOrder(id, items);
    }

    @Operation(summary = "Удалить позицию из заказа")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Позиция удалена"),
            @ApiResponse(responseCode = "404", description = "Заказ или товар не найден")
    })
    @DeleteMapping("/{orderId}/items/{productId}")
    public OrderResponseDTO removeItem(
            @Parameter(description = "ID заказа") @PathVariable int orderId,
            @Parameter(description = "ID товара") @PathVariable int productId) {
        return orderService.removeOrderItem(orderId, productId);
    }

    @Operation(summary = "Обновить статус заказа")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статус обновлён"),
            @ApiResponse(responseCode = "400", description = "Некорректный статус"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден")
    })
    @PatchMapping("/{id}/status")
    public OrderResponseDTO updateStatus(
            @Parameter(description = "ID заказа") @PathVariable int id,
            @Parameter(description = "Новый статус заказа") @RequestParam String status) {
        return orderService.updateStatus(id, status);
    }

    @Operation(summary = "Обновить количество товара в позиции заказа")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Количество обновлено"),
            @ApiResponse(responseCode = "400", description = "Некорректное количество"),
            @ApiResponse(responseCode = "404", description = "Заказ или товар не найден")
    })
    @PatchMapping("/{orderId}/items/{productId}")
    public OrderResponseDTO updateItemQuantity(
            @Parameter(description = "ID заказа") @PathVariable int orderId,
            @Parameter(description = "ID товара") @PathVariable int productId,
            @Parameter(description = "Новое количество") @RequestParam int quantity) {
        return orderService.updateItemQuantity(orderId, productId, quantity);
    }

    @Operation(summary = "Удалить заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Заказ удалён"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @Parameter(description = "ID заказа") @PathVariable int id) {
        orderService.delete(id);
    }
}