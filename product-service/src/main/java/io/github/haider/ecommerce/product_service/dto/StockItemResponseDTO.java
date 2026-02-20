package io.github.haider.ecommerce.product_service.dto;

import lombok.Data;

@Data
public class StockItemResponseDTO {
    private Long productId;
    private Boolean valid;
    private Integer available;
}
