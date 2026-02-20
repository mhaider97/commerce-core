package io.github.haider.ecommerce.checkout_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequestDTO {
    @NotNull(message = "User ID cannot be null")
    private Long userId;
}
