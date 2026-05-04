package com.example.demo.mapper;

import com.example.demo.DTO.OrderRequestDTO;
import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class, ClientMapper.class})
public interface OrderMapper {

    OrderResponseDTO toDto(Order entity);

    @Mapping(target = "client", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "items", ignore = true)
    Order toEntity(OrderRequestDTO dto);
}
