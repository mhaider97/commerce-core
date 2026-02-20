package io.github.haider.ecommerce.checkout_service.dto;

import lombok.Data;

@Data
public class StockItemResponseDTO {
    private Long productId;
    private Boolean valid;
    private Integer available;
}
