package io.github.haider.ecommerce.checkout_service.dto;

import lombok.Data;

import java.util.List;

@Data
public class CartResponseDTO {
    private Long userId;
    private List<ProductResponseDTO> items;
}
