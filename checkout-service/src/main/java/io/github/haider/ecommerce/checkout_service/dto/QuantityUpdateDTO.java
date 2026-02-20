package io.github.haider.ecommerce.checkout_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuantityUpdateDTO {
    @NotNull(message = "Product ID cannot be null")
    private Long productId;

    @NotNull(message = "Operation must be either INCREMENT or DECREMENT")
    private String operation;
}
