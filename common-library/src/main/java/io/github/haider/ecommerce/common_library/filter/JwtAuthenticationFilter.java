package io.github.haider.ecommerce.common_library.filter;

import io.github.haider.ecommerce.common_library.dto.UserResponseDTO;
import io.github.haider.ecommerce.common_library.feign.UserFeignClient;
import io.github.haider.ecommerce.common_library.util.AuthTokenHolder;
import io.github.haider.ecommerce.common_library.util.UserDataHolder;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;

@Slf4j
@Component
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        log.info("Request received on the server {}", request);

        String authorizationHeader = request.getHeader("Authorization");

        String token = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7);
        }

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                AuthTokenHolder.setToken(token);
                UserResponseDTO user = userFeignClient.getLoggedInUser();
                UserDataHolder.setCurrentUser(user);

                log.info("Authorization token is valid, setting up the security context");

                // Convert authorities from strings to SimpleGrantedAuthority objects
                Collection<SimpleGrantedAuthority> authorities = user.getAuthorities().stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        user.getEmail(), null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JwtException e) {
                log.info("Invalid JWT Token");
            }
        }

        try {
            chain.doFilter(request, response);
        } finally {
            log.info("Clearing token and user data from ThreadLocal");
            AuthTokenHolder.clear();
            UserDataHolder.clear();
        }
    }
}
