package com.example.demo.mapper;

import com.example.demo.DTO.ClientRequestDTO;
import com.example.demo.DTO.ClientResponseDTO;
import com.example.demo.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface ClientMapper {

    Client toEntity(ClientRequestDTO dto);


    @Mapping(target = "orders", ignore = true)
    ClientResponseDTO toDto(Client entity);

    void updateEntityFromDto(ClientRequestDTO dto, @MappingTarget Client entity);
}