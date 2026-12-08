package com.project.SpringAI_ProductsApp1.dto;

public record OrderItemRequest(
        int productId,
        int quantity
) {
}