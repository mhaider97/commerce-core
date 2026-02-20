package io.github.haider.ecommerce.user_service.config;

import io.github.haider.ecommerce.user_service.model.Role;
import io.github.haider.ecommerce.user_service.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DatabaseSeeder {

    @Autowired
    private RoleRepository roleRepository;

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            log.info("Seeding the database with sample roles");
            // Check if roles already exist, if not, create them
            if (roleRepository.findByRoleName("ROLE_ADMIN").isEmpty()) {
                roleRepository.save(new Role(null, "ROLE_ADMIN"));
            }
            if (roleRepository.findByRoleName("ROLE_CUSTOMER").isEmpty()) {
                roleRepository.save(new Role(null, "ROLE_CUSTOMER"));
            }
            // Add more roles if needed
        };
    }
}
