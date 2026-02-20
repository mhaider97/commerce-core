package io.github.haider.ecommerce.product_detail_service.repository;

import io.github.haider.ecommerce.product_detail_service.entity.ProductDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductDetailRepository extends JpaRepository<ProductDetail, Long> {
}
