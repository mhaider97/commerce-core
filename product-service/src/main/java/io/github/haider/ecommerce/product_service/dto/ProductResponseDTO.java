package io.github.haider.ecommerce.product_service.dto;

import lombok.Data;

@Data
public class ProductResponseDTO {
    private Long id;
    private String name;
    private String description;
    private String category;
    private String brand;
    private int stockQuantity;
    private ProductDetailDTO productDetail;
}
