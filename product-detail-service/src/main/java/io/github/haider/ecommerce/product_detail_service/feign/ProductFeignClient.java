package io.github.haider.ecommerce.product_detail_service.feign;

import io.github.haider.ecommerce.common_library.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", configuration = FeignConfig.class)
public interface ProductFeignClient {

    @GetMapping("/api/v1/products/exists/{productId}")
    boolean isProductExists(@PathVariable("productId") Long productId);
}
