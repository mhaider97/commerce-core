package io.github.haider.ecommerce.checkout_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetailResponseDTO {
    private String size;
    private String color;
    private double price;
    private String material;
    private String design;
}
