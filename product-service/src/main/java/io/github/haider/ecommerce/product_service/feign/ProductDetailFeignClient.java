package io.github.haider.ecommerce.product_service.feign;

import io.github.haider.ecommerce.common_library.config.FeignConfig;
import io.github.haider.ecommerce.product_service.dto.ProductDetailDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "product-detail-service", configuration = FeignConfig.class)
public interface ProductDetailFeignClient {

    @DeleteMapping("/api/v1/product-details/{productId}")
    void deleteProductDetails(@PathVariable("productId") Long productId);

    @GetMapping("/api/v1/product-details/{productId}")
    ProductDetailDTO getProductDetails(@PathVariable("productId") Long productId);
}
