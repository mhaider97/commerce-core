package io.github.haider.ecommerce.product_detail_service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@Slf4j
@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
@ComponentScan(basePackages = {"io.github.haider.ecommerce"})
public class ProductDetailServiceApplication {

	public static void main(String[] args) {
		log.info("Starting product-detail-service Server...");
		SpringApplication.run(ProductDetailServiceApplication.class, args);
		log.info("Product detail service started successfully.");
	}

}
