package com.project.SpringAI_ProductsApp1.service;

import com.project.SpringAI_ProductsApp1.model.Product;
import com.project.SpringAI_ProductsApp1.repo.ProductRepo;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo productRepo;

    private final ChatClient chatClient;

    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    public Product getProductById(int productId) {

        return productRepo.findById(productId).orElse(new Product(-1));
    }

    public Product addOrUpdateProduct(Product product, MultipartFile image) throws IOException {
        product.setImageName(image.getOriginalFilename());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());
        return productRepo.save(product);
    }

    public void deleteProductById(int productId) {

        productRepo.deleteById(productId);
    }

    public List<Product> searchProducts(String keyword) {

        return productRepo.searchProducts(keyword);
    }

    public String generateDescription(String name, String category) {

        String prompt = String.format("""
            Generate a professional and concise product description.

            Product Name: %s
            Category: %s

            Requirements:
            - Clearly describe the product.
            - Highlight its main features and benefits.
            - Use simple, professional language.
            - Avoid jargon and unnecessary details.
            - Do not invent product specifications.
            - Limit the description to 250 characters maximum.
            - Return only the description.
            """, name, category);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}