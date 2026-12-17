package com.testing.SpringUnitTesting1.repository;


import com.testing.SpringUnitTesting1.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByName(String name);
}

