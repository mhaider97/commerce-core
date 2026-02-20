package io.github.haider.ecommerce.product_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockValidationRequestDTO {
    @NotNull(message = "Items cannot be null")
    private List<StockItemRequestDTO> items;
}
