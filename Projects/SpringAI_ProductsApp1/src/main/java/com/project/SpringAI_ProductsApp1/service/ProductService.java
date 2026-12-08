package com.project.SpringAI_ProductsApp1.service;

import com.project.SpringAI_ProductsApp1.model.Product;
import com.project.SpringAI_ProductsApp1.repo.OrderItemRepo;
import com.project.SpringAI_ProductsApp1.repo.ProductRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo productRepo;

    private final ChatClient chatClient;

    private final AiImageGeneratorService aiImageGeneratorService;

    private final OrderItemRepo orderItemRepo;

    private final VectorStore vectorStore;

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


        Product savedProduct = productRepo.save(product);

        String content = String.format("""
                
                Product Name: %s
                Description: %s
                Brand: %s
                Category: %s
                Price: %.2f
                Release Date: %s
                Available: %s
                Stock: %s
                """,
                savedProduct.getName(),
                savedProduct.getDescription(),
                savedProduct.getBrand(),
                savedProduct.getCategory(),
                savedProduct.getPrice(),
                savedProduct.getReleaseDate(),
                savedProduct.isProductAvailable(),
                savedProduct.getStockQuantity()
        );

        Document document = new Document(
                UUID.randomUUID().toString(),
                content,
                Map.of("productId", String.valueOf(savedProduct.getId()))
        );

        vectorStore.add(List.of(document));
        return savedProduct;
    }

    @Transactional
    public void deleteProductById(int productId) {

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        orderItemRepo.deleteByProduct(product);

        productRepo.delete(product);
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

    public byte[] generateImage(String name, String category, String description) {

        String prompt = String.format("""
                Generate a highly realistic, professional-grade e-commerce product image.
                
                     Product Details:
                     - Category: %s
                     - Name: '%s'
                     - Description: %s
                
                     Requirements:
                     - Use a clean, minimalistic, white or very light grey background.
                     - Ensure the product is well-lit with soft, natural-looking lighting.
                     - Add realistic shadows and soft reflections to ground the product naturally.
                     - No humans, brand logos, watermarks, or text overlays should be visible.
                     - Showcase the product from its most flattering angle that highlights key features.
                     - Ensure the product occupies a prominent position in the frame, centered or slightly off-centered.
                     - Maintain a high resolution and sharpness, ensuring all textures, colors, and details are clear.
                     - Follow the typical visual style of top e-commerce websites like Amazon, Flipkart, or Shopify.
                     - Make the product appear life-like and professionally photographed in a studio setup.
                     - The final image should look immediately ready for use on an e-commerce website without further editing.
                     """, name, category, description);

        byte[] aiImage = aiImageGeneratorService.generateImage(prompt);
        return aiImage;
    }
}