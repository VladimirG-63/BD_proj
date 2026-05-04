package com.example.demo.service;

import com.example.demo.DTO.ClientRequestDTO;
import com.example.demo.DTO.ClientResponseDTO;
import com.example.demo.exception_handling.ResourceNotFoundException;
import com.example.demo.exception_handling.ValidationException;
import com.example.demo.mapper.ClientMapper;
import com.example.demo.model.Client;
import com.example.demo.model.Order;
import com.example.demo.repository.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Autowired
    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    public ClientResponseDTO addClient(ClientRequestDTO dto) {
        log.debug("Creating client with email: {}", dto.getEmail());
        if (clientRepository.existsByEmailAndIdNot(dto.getEmail(), null)) {
            throw new ValidationException("Клиент с таким email уже существует");
        }
        Client client = clientMapper.toEntity(dto);
        Client saved = clientRepository.save(client);
        log.info("Client created with ID: {}", saved.getId());
        return clientMapper.toDto(saved);
    }


    @Transactional(readOnly = true)
    public Page<ClientResponseDTO> getAll(String name, String surname, String email, String phone, Pageable pageable) {

        name = (name == null) ? "" : name.trim();
        surname = (surname == null) ? "" : surname.trim();
        email = (email == null) ? "" : email.trim();
        phone = (phone == null) ? "" : phone.trim();

        return clientRepository.findByFilters(name, surname, email, phone, pageable)
                .map(clientMapper::toDto);
    }


    @Transactional(readOnly = true)
    public ClientResponseDTO getById(int id) {
        log.debug("Fetching client by ID: {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент с ID " + id + " не найден"));

        return clientMapper.toDto(client);
    }

    public ClientResponseDTO update(int id, ClientRequestDTO dto) {
        log.debug("Updating client ID: {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент с ID " + id + " не найден"));
        if (StringUtils.hasText(dto.getEmail()) && clientRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new ValidationException("Этот email уже занят другим клиентом");
        }
        clientMapper.updateEntityFromDto(dto, client);
        Client updated = clientRepository.save(client);
        log.info("Client ID: {} updated", id);
        return clientMapper.toDto(updated);
    }

    @Transactional
    public void delete(int id) {
        log.debug("Deleting client ID: {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент с ID " + id + " не найден"));
        if (client.getOrders() != null) {
            for (Order order : client.getOrders()) {
                order.setClient(null);
            }
        }
        clientRepository.delete(client);
        log.info("Client ID: {} deleted", id);
    }
}