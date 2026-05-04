package com.example.demo.mapper;

import com.example.demo.DTO.EmployeeRequestDTO;
import com.example.demo.DTO.EmployeeResponseDTO;
import com.example.demo.model.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", expression = "java(mapRole(dto.getRole()))")
    Employee toEntity(EmployeeRequestDTO dto);

    @Mapping(target = "role", expression = "java(entity.getRole() != null ? entity.getRole().name() : null)")
    EmployeeResponseDTO toDto(Employee entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", expression = "java(dto.getRole() != null ? mapRole(dto.getRole()) : entity.getRole())")
    void updateEntityFromDto(EmployeeRequestDTO dto, @MappingTarget Employee entity);

    default RoleType mapRole(String role) {
        if (role == null) {
            return null;
        } else {
            return RoleType.fromString(role);
        }
    }
}