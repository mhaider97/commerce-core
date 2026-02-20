package io.github.haider.ecommerce.product_detail_service.controller;

import io.github.haider.ecommerce.product_detail_service.dto.ProductDetailDTO;
import io.github.haider.ecommerce.product_detail_service.entity.ProductDetail;
import io.github.haider.ecommerce.product_detail_service.service.ProductDetailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ProductDetailController {

    @Autowired
    private ProductDetailService productDetailService;

    @PostMapping("/product-details/{productId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductDetail> addProductDetail(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDetailDTO productDetailDTO) {
        return ResponseEntity.ok(productDetailService.addProductDetail(productId, productDetailDTO));
    }

    @DeleteMapping("/product-details/{productId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteProductDetail(@PathVariable Long productId) {
        productDetailService.deleteProductDetail(productId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/product-details/{productId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductDetail> updateProductDetail(
            @PathVariable Long productId,
            @Valid @RequestBody ProductDetailDTO productDetailDTO) {
        return ResponseEntity.ok(productDetailService.updateProductDetail(productId, productDetailDTO));
    }

    @GetMapping("/product-details/{productId}")
    public ResponseEntity<ProductDetail> getProductDetailById(@PathVariable Long productId) {
        return ResponseEntity.ok(productDetailService.getProductDetailById(productId));
    }
}
