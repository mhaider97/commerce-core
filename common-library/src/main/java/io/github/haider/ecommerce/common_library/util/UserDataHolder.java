package io.github.haider.ecommerce.common_library.util;

import io.github.haider.ecommerce.common_library.dto.UserResponseDTO;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserDataHolder {
    private static final ThreadLocal<UserResponseDTO> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(UserResponseDTO user) {
        log.info("Setting up user context in ThreadLocal");
        currentUser.set(user);
    }

    public static UserResponseDTO getCurrentUser() {
        return currentUser.get();
    }

    public static void clear() {
        log.info("Removing the user context from ThreadLocal");
        currentUser.remove();
    }
}
