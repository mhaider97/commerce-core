package io.github.haider.ecommerce.common_library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
    private Long userId;
    private String name;
    private String email;
    private String mobile;
    private Set<String> roles; // The role names (e.g., ["ROLE_ADMIN", "ROLE_USER"])
    private Collection<String> authorities; // List of authorities as strings
}