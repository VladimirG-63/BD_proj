package com.example.demo.controller;

import com.example.demo.DTO.ProductRequestDTO;
import com.example.demo.DTO.ProductResponseDTO;
import com.example.demo.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@Tag(name = "Products", description = "Управление товарами")
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Добавить товар")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар добавлен"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    @PostMapping
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO dto) {
        return productService.add(dto);
    }

    @Operation(summary = "Получить список товаров")
    @ApiResponse(responseCode = "200", description = "Список товаров")
    @GetMapping
    public Page<ProductResponseDTO> getAll(
            @Parameter(description = "Фильтр по названию") @RequestParam(required = false) String name,
            @Parameter(description = "Минимальная цена") @RequestParam(required = false) Double min,
            @Parameter(description = "Максимальная цена") @RequestParam(required = false) Double max,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return productService.getAll(name, min, max, pageable);
    }

    @Operation(summary = "Получить товар по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар найден"),
            @ApiResponse(responseCode = "404", description = "Товар не найден")
    })
    @GetMapping("/{id}")
    public ProductResponseDTO getById(
            @Parameter(description = "ID товара") @PathVariable int id) {
        return productService.getById(id);
    }

    @Operation(summary = "Обновить данные товара")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Данные обновлены"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "404", description = "Товар не найден")
    })
    @PutMapping("/{id}")
    public ProductResponseDTO update(
            @Parameter(description = "ID товара") @PathVariable int id,
            @Valid @RequestBody ProductRequestDTO dto) {
        return productService.update(id, dto);
    }

    @Operation(summary = "Удалить товар")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Товар удалён"),
            @ApiResponse(responseCode = "404", description = "Товар не найден")
    })
    @DeleteMapping("/{id}")
    public void delete(
            @Parameter(description = "ID товара") @PathVariable int id) {
        productService.delete(id);
    }
}