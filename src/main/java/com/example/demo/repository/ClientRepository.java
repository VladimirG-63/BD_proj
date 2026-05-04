package com.example.demo.repository;

import com.example.demo.model.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.repository.query.Param;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {
    boolean existsByEmailAndIdNot(String email, Integer id);

    @Query("SELECT c FROM Client c WHERE " +
            "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:surname IS NULL OR LOWER(c.surname) LIKE LOWER(CONCAT('%', :surname, '%'))) AND " +
            "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:phone IS NULL OR c.phone LIKE CONCAT('%', :phone, '%'))")
    Page<Client> findByFilters(
            @Param("name") String name, 
            @Param("surname") String surname, 
            @Param("email") String email, 
            @Param("phone") String phone, 
            Pageable pageable);
}