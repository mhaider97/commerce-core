package io.github.haider.ecommerce.checkout_service.model;

import io.github.haider.ecommerce.checkout_service.dto.StockItemDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    @Id
    private Long userId;

    @Column
    @ElementCollection
    private List<StockItemDTO> items = new ArrayList<>();
}
