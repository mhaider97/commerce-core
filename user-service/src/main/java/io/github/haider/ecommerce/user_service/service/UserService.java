package io.github.haider.ecommerce.user_service.service;

import io.github.haider.ecommerce.user_service.dto.UserDto;
import io.github.haider.ecommerce.user_service.dto.UserResponseDTO;
import io.github.haider.ecommerce.user_service.exception.CustomException;
import io.github.haider.ecommerce.user_service.mapper.UserMapper;
import io.github.haider.ecommerce.user_service.model.Role;
import io.github.haider.ecommerce.user_service.model.User;
import io.github.haider.ecommerce.user_service.repository.RoleRepository;
import io.github.haider.ecommerce.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(UserDto userDto, String roleName) {
        log.info("Starting with registering user {}", userDto.getEmail());
        if (userRepository.findByEmail(userDto.getEmail()).isPresent()) {
            throw new CustomException("Email already exists", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setEmail(userDto.getEmail());
        user.setName(userDto.getName());
        user.setMobile(userDto.getMobile());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));

        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new CustomException("Role not found", HttpStatus.NOT_FOUND));
        log.info("Provided role is valid {}", roleName);
        user.setRoles(Collections.singleton(role));

        return userRepository.save(user);
    }

    public User updateUser(UserDto userDto) {
        log.info("Getting the current logged in user from security context {}", userDto.getEmail());
        // Get authentication details
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            log.info("User is not logged in {}", userDto.getEmail());
            throw new CustomException("User not authenticated", HttpStatus.UNAUTHORIZED);
        }

        // Retrieve the logged-in user's email
        String loggedInUserEmail = (String) authentication.getPrincipal();
        log.info("Logged in user email {}", loggedInUserEmail);

        // Find the logged-in user
        User loggedInUser = userRepository.findByEmail(loggedInUserEmail)
                .orElseThrow(() -> new CustomException("Logged in user not found", HttpStatus.NOT_FOUND));
        log.info("User with email {} exists in the database", loggedInUser.getEmail());

        // Check if the email already exists and it's not the logged-in user's email
        Optional<User> existingUser = userRepository.findByEmail(userDto.getEmail());
        if (existingUser.isPresent() && !existingUser.get().getEmail().equals(loggedInUser.getEmail())) {
            log.info("User with email {} already exists", existingUser.get().getEmail());
            throw new CustomException("Email is already in use by another user", HttpStatus.BAD_REQUEST);
        }

        // Update the user's information
        loggedInUser.setName(userDto.getName());
        loggedInUser.setMobile(userDto.getMobile());
        loggedInUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        loggedInUser.setEmail(userDto.getEmail());

        // Save the updated user
        log.info("Creating user in the database {}", userDto.getEmail());
        return userRepository.save(loggedInUser);
    }

    public UserResponseDTO findCurrentUser(){
        log.info("Getting the current logged in user from security context");

        // Get authentication details
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            log.info("User is not logged in");
            throw new CustomException("User not authenticated", HttpStatus.UNAUTHORIZED);
        }

        // Retrieve the logged-in user's email
        String loggedInUserEmail = (String) authentication.getPrincipal();
        log.info("User is logged in with email {}", loggedInUserEmail);

        // Find the logged-in user
        User user = userRepository.findByEmail(loggedInUserEmail)
                .orElseThrow(() -> new CustomException("Logged in user not found", HttpStatus.NOT_FOUND));
        log.info("User {} exists in the database", user.getEmail());

        // Generate the Response DTO
        log.info("Converting the User object to UserResponseDTO");
        return UserMapper.toDTO(user);
    }

    public User findUserByEmail(String email){
        log.info("Fetching the user from the database {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
    }

    public List<User> listAllUsers(){
        log.info("Listing all the users");
        return userRepository.findAll();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Fetching the user with email {}", username);
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
