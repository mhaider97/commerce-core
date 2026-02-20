package io.github.haider.ecommerce.configuration_server;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
@Slf4j
public class ConfigurationServerApplication {

	public static void main(String[] args) {
		log.info("Starting Centralized Configuration Server...");
		SpringApplication.run(ConfigurationServerApplication.class, args);
		log.info("Centralized Configuration Server started successfully.");
	}

}
