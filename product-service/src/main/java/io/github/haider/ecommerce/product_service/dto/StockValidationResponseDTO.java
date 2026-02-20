package io.github.haider.ecommerce.product_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockValidationResponseDTO {
    private List<StockItemResponseDTO> items;
}
