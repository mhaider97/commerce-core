package io.github.haider.ecommerce.product_service.dto;

import lombok.Data;

@Data
public class ProductDetailDTO {
    private String size;
    private String color;
    private double price;
    private String material;
    private String design;
}
