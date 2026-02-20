package io.github.haider.ecommerce.checkout_service.model;

import io.github.haider.ecommerce.checkout_service.dto.StockItemDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private double totalAmount;

    @Column
    @ElementCollection
    private List<StockItemDTO> products = new ArrayList<>();
}
