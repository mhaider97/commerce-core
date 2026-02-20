package io.github.haider.ecommerce.user_service.controller;

import io.github.haider.ecommerce.user_service.dto.LoginRequest;
import io.github.haider.ecommerce.user_service.dto.LoginResponse;
import io.github.haider.ecommerce.user_service.dto.UserDto;
import io.github.haider.ecommerce.user_service.dto.UserResponseDTO;
import io.github.haider.ecommerce.user_service.model.User;
import io.github.haider.ecommerce.user_service.service.AuthService;
import io.github.haider.ecommerce.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @PostMapping("/public/register")
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserDto userDto) {
        User user = userService.registerUser(userDto, "ROLE_CUSTOMER");
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/public/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/protected/update")
    public ResponseEntity<User> updateUser(@Valid @RequestBody UserDto userDto) {
        User user = userService.updateUser(userDto);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/protected/list")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<User>> listAllUsers(){
        return ResponseEntity.ok(userService.listAllUsers());
    }

    @PostMapping("/public/admin")
    @ConditionalOnProperty(name = "admin.endpoint.enabled", havingValue = "true")
    public ResponseEntity<?> registerAdmin(@Valid @RequestBody UserDto userDto) {
        User admin = userService.registerUser(userDto, "ROLE_ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED).body(admin);
    }

    @GetMapping("/protected/current")
    public ResponseEntity<UserResponseDTO> currentLoggedUser(){
        return ResponseEntity.ok(userService.findCurrentUser());
    }
}
