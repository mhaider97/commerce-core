package io.github.haider.ecommerce.checkout_service.feign;

import io.github.haider.ecommerce.checkout_service.dto.ProductResponseDTO;
import io.github.haider.ecommerce.checkout_service.dto.StockValidationRequestDTO;
import io.github.haider.ecommerce.checkout_service.dto.StockValidationResponseDTO;
import io.github.haider.ecommerce.common_library.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "product-service", configuration = FeignConfig.class)
public interface ProductServiceFeignClient {
    @GetMapping("/api/v1/products/exists/{productId}")
    boolean isProductExists(@PathVariable("productId") Long productId);

    @PostMapping("/api/v1/products/validate-stock")
    StockValidationResponseDTO validateStock(@RequestBody StockValidationRequestDTO request);

    @GetMapping("/api/v1/products/{productId}")
    ProductResponseDTO fetchProductData(@PathVariable("productId") Long productId);

}
