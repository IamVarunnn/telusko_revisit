package com.project.SpringAI_ProductsApp1.repo;

import com.project.SpringAI_ProductsApp1.model.OrderItem;
import com.project.SpringAI_ProductsApp1.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepo extends JpaRepository<OrderItem, Integer> {

    void deleteByProduct(Product product);
}