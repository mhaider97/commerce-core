package io.github.haider.ecommerce.common_library.feign;

import io.github.haider.ecommerce.common_library.config.FeignConfig;
import io.github.haider.ecommerce.common_library.dto.UserResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "user-service", configuration = FeignConfig.class)
public interface UserFeignClient {
    @GetMapping("/api/v1/users/protected/current")
    UserResponseDTO getLoggedInUser();
}
