package io.github.haider.ecommerce.user_service.service;

import io.github.haider.ecommerce.user_service.dto.LoginRequest;
import io.github.haider.ecommerce.user_service.dto.LoginResponse;
import io.github.haider.ecommerce.user_service.exception.CustomException;
import io.github.haider.ecommerce.user_service.model.User;
import io.github.haider.ecommerce.user_service.repository.UserRepository;
import io.github.haider.ecommerce.user_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("Invalid email or password", HttpStatus.UNAUTHORIZED));
        log.info("User with email {} exists in database", user.getEmail());

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.info("Provided password is incorrect {}", request.getPassword());
            throw new CustomException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token, user.getRoles());
    }
}
