package com.example.demo.service;

import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.DTO.EmployeeRequestDTO;
import com.example.demo.DTO.EmployeeResponseDTO;
import com.example.demo.model.*;
import com.example.demo.exception_handling.ResourceNotFoundException;
import com.example.demo.exception_handling.ValidationException;
import com.example.demo.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    public EmployeeResponseDTO addEmployee(EmployeeRequestDTO dto) {
        log.debug("Creating employee with email: {}", dto.getEmail());
        validateRequiredFields(dto);
        validateEmail(dto.getEmail(), null);
        validatePassword(dto.getPassword());
        Employee employee = employeeMapper.toEntity(dto);
        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with ID: {}", saved.getId());
        return employeeMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> getAll(String name, String roleString, Pageable pageable) {

        name = (name == null) ? "" : name.trim();

        RoleType role = null;
        if (roleString != null && !roleString.trim().isEmpty()) {
            role = RoleType.fromString(roleString);
        }

        return employeeRepository.findByFilters(name, role, pageable)
                .map(employeeMapper::toDto);
    }

    @Transactional(readOnly = true)
    public EmployeeResponseDTO getById(int id) {
        log.debug("Fetching employee by ID: {}", id);
        Employee employee = getEmployeeEntityById(id);
        return employeeMapper.toDto(employee);
    }

    public EmployeeResponseDTO update(int id, EmployeeRequestDTO dto) {
        log.debug("Updating employee ID: {}", id);
        Employee employee = getEmployeeEntityById(id);
        if (dto.getName() != null && dto.getName().trim().isEmpty()) throw new ValidationException("Имя не может быть пустым");
        if (dto.getSurname() != null && dto.getSurname().trim().isEmpty()) throw new ValidationException("Фамилия не может быть пустой");
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            validateEmail(dto.getEmail(), id);
        }
        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            validatePassword(dto.getPassword());
        }
        employeeMapper.updateEntityFromDto(dto, employee);
        Employee updated = employeeRepository.save(employee);
        log.info("Employee ID: {} updated successfully", id);
        return employeeMapper.toDto(updated);
    }

    public void delete(int id) {
        log.debug("Deleting employee ID: {}", id);
        Employee employee = getEmployeeEntityById(id);
        employeeRepository.delete(employee);
        log.info("Employee ID: {} deleted", id);
    }

    private Employee getEmployeeEntityById(int id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Сотрудник с ID " + id + " не найден"));
    }

    private void validateRequiredFields(EmployeeRequestDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) throw new ValidationException("Имя не может быть пустым");
        if (dto.getSurname() == null || dto.getSurname().trim().isEmpty()) throw new ValidationException("Фамилия не может быть пустой");
    }

    private void validateEmail(String email, Integer excludeId) {
        if (email == null || email.trim().isEmpty()) throw new ValidationException("Email не может быть пустым");
        if (employeeRepository.existsByEmailAndIdNot(email, excludeId)) throw new ValidationException("Сотрудник с таким Email уже существует");
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 6) throw new ValidationException("Пароль должен содержать минимум 6 символов");
    }
}