package io.github.haider.ecommerce.common_library.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuthTokenHolder {
    private static final ThreadLocal<String> currentToken = new ThreadLocal<>();

    public static void setToken(String token) {
        log.info("Setting up token in ThreadLocal");
        currentToken.set(token);
    }

    public static String getToken() {
        return currentToken.get();
    }

    public static void clear() {
        log.info("Removing the token from ThreadLocal");
        currentToken.remove();
    }
}
