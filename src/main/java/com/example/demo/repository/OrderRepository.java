package com.example.demo.repository;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    @EntityGraph(attributePaths = {"items", "client"})
    Page<Order> findAll(Pageable pageable);
    @EntityGraph(attributePaths = {"items", "client"})
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN o.items i WHERE " +
            "(:status IS NULL OR o.status = :status) AND " +
            "(:date IS NULL OR CAST(o.createdAt AS date) = CAST(:date AS date)) AND " +
            "(:productId IS NULL OR i.product.id = :productId)")

    Page<Order> findByFilters(@Param("status") OrderStatus status,
                              @Param("date") LocalDateTime date,
                              @Param("productId") Integer productId,
                              Pageable pageable);
}