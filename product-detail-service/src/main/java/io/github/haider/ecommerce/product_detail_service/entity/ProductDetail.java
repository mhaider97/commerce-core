package io.github.haider.ecommerce.product_detail_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "product-details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetail {

    @Id
    private Long productId;  // Using productId as the primary key

    @Column(nullable = false)
    private String size;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private double price;

    @Column(nullable = false)
    private String material;

    @Column(nullable = false)
    private String design;
}
