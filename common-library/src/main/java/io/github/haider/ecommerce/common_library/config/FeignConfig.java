package io.github.haider.ecommerce.common_library.config;

import io.github.haider.ecommerce.common_library.util.AuthTokenHolder;
import feign.RequestInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            log.info("Setting up the token for downstream calls");
            String authToken = AuthTokenHolder.getToken();
            if (authToken != null) {
                requestTemplate.header("Authorization", "Bearer " + authToken);
            }
        };
    }
}
