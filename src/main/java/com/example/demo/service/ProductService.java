package com.example.demo.service;

import com.example.demo.DTO.ProductRequestDTO;
import com.example.demo.DTO.ProductResponseDTO;
import com.example.demo.exception_handling.ResourceNotFoundException;
import com.example.demo.exception_handling.ValidationException;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Product;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductMapper productMapper;

    @Autowired
    public ProductService(ProductRepository productRepository, OrderItemRepository orderItemRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.productMapper = productMapper;
    }

    public ProductResponseDTO add(ProductRequestDTO dto) {
        log.debug("Adding product: {}", dto.getName());
        if (productRepository.existsByNameAndIdNot(dto.getName(), null)) {
            throw new ValidationException("Товар с таким названием уже существует");
        }
        Product saved = productRepository.save(productMapper.toEntity(dto));
        log.info("Product created with ID: {}", saved.getId());
        return productMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getAll(String name, Double min, Double max, Pageable p) {
        name = (name == null) ? "" : name.trim();

        return productRepository.findByFilters(name, min, max, p).map(productMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getById(int id) {
        log.debug("Fetching product by ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Товар с ID " + id + " не найден"));
        return productMapper.toDto(product);
    }

    public void delete(int id) {
        log.debug("Deleting product ID: {}", id);
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Товар с ID " + id + " не найден");
        }
        if (orderItemRepository.existsByProductId(id)) {
            throw new ValidationException("Нельзя удалить товар: он есть в заказах");
        }
        productRepository.deleteById(id);
        log.info("Product ID: {} deleted", id);
    }

    public ProductResponseDTO update(int id, ProductRequestDTO dto) {
        log.debug("Updating product ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Товар не найден"));
        if (dto.getName() != null && productRepository.existsByNameAndIdNot(dto.getName(), id)) {
            throw new ValidationException("Название уже занято другим товаром");
        }
        productMapper.updateEntityFromDto(dto, product);
        Product updated = productRepository.save(product);
        log.info("Product ID: {} updated", id);
        return productMapper.toDto(updated);
    }
}