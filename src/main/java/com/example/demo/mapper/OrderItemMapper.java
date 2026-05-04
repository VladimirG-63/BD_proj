package com.example.demo.mapper;

import com.example.demo.DTO.OrderItemResponseDTO;
import com.example.demo.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "price", source = "product.price")
    OrderItemResponseDTO toDto(OrderItem entity);
}