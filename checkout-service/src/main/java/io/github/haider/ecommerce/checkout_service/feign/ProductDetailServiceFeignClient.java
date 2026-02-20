package io.github.haider.ecommerce.checkout_service.feign;

import io.github.haider.ecommerce.checkout_service.dto.ProductDetailResponseDTO;
import io.github.haider.ecommerce.common_library.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-detail-service", configuration = FeignConfig.class)
public interface ProductDetailServiceFeignClient {
    @GetMapping("/api/v1/product-details/{productId}")
    ProductDetailResponseDTO getProductDetail(@PathVariable("productId") Long productId);
}
