package io.github.haider.ecommerce.user_service.dto;

import io.github.haider.ecommerce.user_service.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private Set<Role> role;
}
