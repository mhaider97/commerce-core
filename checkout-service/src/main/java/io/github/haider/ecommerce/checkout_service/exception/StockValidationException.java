package io.github.haider.ecommerce.checkout_service.exception;

import io.github.haider.ecommerce.checkout_service.dto.StockItemResponseDTO;
import lombok.Getter;

import java.util.List;

@Getter
public class StockValidationException extends RuntimeException {
    private final List<StockItemResponseDTO> stockItemResponseDTOS;

    public StockValidationException(String message, List<StockItemResponseDTO> itemResponseDTOS) {
        super(message);
        this.stockItemResponseDTOS = itemResponseDTOS;
    }
}
