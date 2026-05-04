package com.example.demo.service;

import com.example.demo.DTO.OrderItemRequestDTO;
import com.example.demo.DTO.OrderRequestDTO;
import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.exception_handling.ResourceNotFoundException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.model.*;
import com.example.demo.repository.ClientRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final OrderMapper orderMapper;
    private final ProductRepository productRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, ClientRepository clientRepository, OrderMapper orderMapper, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.orderMapper = orderMapper;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponseDTO addItemsToOrder(int orderId, List<OrderItemRequestDTO> itemsDto) {
        log.debug("Adding {} item(s) to order ID: {}", itemsDto.size(), orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));
        for (OrderItemRequestDTO dto : itemsDto) {
            Product product = productRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Товар с ID " + dto.getProductId() + " не найден"));
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(dto.getQuantity());
            order.getItems().add(item);
        }
        Order saved = orderRepository.save(order);
        log.info("Added {} item(s) to order ID: {}", itemsDto.size(), orderId);
        return orderMapper.toDto(saved);
    }

    @Transactional
    public OrderResponseDTO removeOrderItem(int orderId, int productId) {
        log.debug("Removing product ID: {} from order ID: {}", productId, orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));
        order.getItems().removeIf(item -> item.getProduct().getId() == productId);
        log.info("Product ID: {} removed from order ID: {}", productId, orderId);
        return orderMapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public OrderResponseDTO updateItemQuantity(int orderId, int productId, int newQuantity) {
        log.debug("Updating quantity for product ID: {} in order ID: {} to {}", productId, orderId, newQuantity);
        if (newQuantity <= 0) {
            return removeOrderItem(orderId, productId);
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ не найден"));
        OrderItem itemToUpdate = order.getItems().stream()
                .filter(item -> item.getProduct().getId() == productId)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Товар с ID " + productId + " не найден в этом заказе"));
        itemToUpdate.setQuantity(newQuantity);
        log.info("Quantity updated for product ID: {} in order ID: {}", productId, orderId);
        return orderMapper.toDto(orderRepository.save(order));
    }

    public OrderResponseDTO addOrder(OrderRequestDTO dto) {
        log.debug("Creating order for client ID: {}", dto.getClientId());
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Клиент для заказа не найден"));
        Order order = orderMapper.toEntity(dto);
        order.setClient(client);
        Order saved = orderRepository.save(order);
        log.info("Order created with ID: {}", saved.getId());
        return orderMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAll(String status, LocalDateTime date, Integer productId, Pageable pageable) {

        if (status == null && date == null && productId == null) {
            return orderRepository.findAll(pageable).map(orderMapper::toDto);
        }

        OrderStatus orderStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                orderStatus = OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Неверный статус заказа");
            }
        }
        return orderRepository.findByFilters(orderStatus, date, productId, pageable)
                .map(orderMapper::toDto);
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getById(int id) {
        log.debug("Fetching order by ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ с ID " + id + " не найден"));
        return orderMapper.toDto(order);
    }

    public OrderResponseDTO updateStatus(int id, String status) {
        log.debug("Updating status for order ID: {} to {}", id, status);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заказ с ID " + id + " не найден"));
        order.setStatus(OrderStatus.valueOf(status.toUpperCase()));
        Order saved = orderRepository.save(order);
        log.info("Order ID: {} status changed to {}", id, status);
        return orderMapper.toDto(saved);
    }

    public void delete(int id) {
        log.debug("Deleting order ID: {}", id);
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Заказ с ID " + id + " не найден");
        }
        orderRepository.deleteById(id);
        log.info("Order ID: {} deleted", id);
    }
}