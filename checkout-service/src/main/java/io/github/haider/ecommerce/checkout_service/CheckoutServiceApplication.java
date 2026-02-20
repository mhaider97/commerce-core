package io.github.haider.ecommerce.checkout_service;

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
public class CheckoutServiceApplication {

	public static void main(String[] args) {
		log.info("Starting checkout-service Server...");
		SpringApplication.run(CheckoutServiceApplication.class, args);
		log.info("Checkout service started successfully.");
	}

}
