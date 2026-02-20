package io.github.haider.ecommerce.product_service.controller;

import io.github.haider.ecommerce.product_service.dto.ProductDTO;
import io.github.haider.ecommerce.product_service.dto.ProductResponseDTO;
import io.github.haider.ecommerce.product_service.dto.StockValidationRequestDTO;
import io.github.haider.ecommerce.product_service.dto.StockValidationResponseDTO;
import io.github.haider.ecommerce.product_service.entity.Product;
import io.github.haider.ecommerce.product_service.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/products")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Product> addProduct(@Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.addProduct(productDTO));
    }

    @DeleteMapping("/products/{productId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/products/{productId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Product> updateProduct(@PathVariable Long productId, @Valid @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(productService.updateProduct(productId, productDTO));
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long productId) {
        return ResponseEntity.ok(productService.getProductById(productId));
    }

    @GetMapping("/products/exists/{productId}")
    public ResponseEntity<Boolean> isProductExists(@PathVariable Long productId) {
        return ResponseEntity.ok(productService.isProductExists(productId));
    }

    @PostMapping("/products/validate-stock")
    public ResponseEntity<StockValidationResponseDTO> validateStock(
            @RequestBody StockValidationRequestDTO request){
        return ResponseEntity.ok(productService.validateIfStockExists(request));
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
}
