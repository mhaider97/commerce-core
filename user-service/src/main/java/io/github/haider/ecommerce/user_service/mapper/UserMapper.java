package io.github.haider.ecommerce.user_service.mapper;

import io.github.haider.ecommerce.user_service.dto.UserResponseDTO;
import io.github.haider.ecommerce.user_service.model.Role;
import io.github.haider.ecommerce.user_service.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class UserMapper {

    public static UserResponseDTO toDTO(User user) {
        log.info("Converting the user {} to Response Object ", user.getEmail());
        // Convert roles to role names (which act as authorities)
        Set<String> roles = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());

        // Convert roles to authorities (as role names)
        Collection<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new UserResponseDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getMobile(),
                roles,
                authorities
        );
    }
}
