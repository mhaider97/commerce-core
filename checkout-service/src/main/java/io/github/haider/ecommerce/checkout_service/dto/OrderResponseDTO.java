package io.github.haider.ecommerce.checkout_service.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderResponseDTO {
    private Long orderId;
    private Long userId;
    private double totalAmount;
    private List<StockItemDTO> products;
}
