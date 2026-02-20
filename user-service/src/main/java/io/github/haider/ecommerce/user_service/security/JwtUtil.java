package io.github.haider.ecommerce.user_service.security;

import io.github.haider.ecommerce.user_service.exception.CustomException;
import io.github.haider.ecommerce.user_service.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String base64EncodedKey;

    @Value("${jwt.expiration}")
    private Long expirationTime;

    private SecretKey secretKey;

    public String generateToken(User user) {
        log.info("Generating the JWT token for user {}", user.getEmail());
        this.secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(this.base64EncodedKey));
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("role", user.getRoles())
                .claim("name", user.getName())
                .claim("id", user.getUserId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) // 1 hour
                .signWith(secretKey)
                .compact();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        if (this.validateToken(token)){
            log.info("Passed token is valid");
            // Use parserBuilder() and build the parser
            JwtParserBuilder parserBuilder = Jwts.parserBuilder().setSigningKey(secretKey);
            return parserBuilder.build().parseClaimsJws(token).getBody();
        } else {
            log.info("Passed token is invalid {}", token);
            throw new CustomException("Invalid Token", HttpStatus.UNAUTHORIZED);
        }
    }

    public String getEmailFromToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Boolean validateToken(String token) {
        try {
            // Parse the token and check the claims
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)  // Use the secret key to validate the token's signature
                    .build()
                    .parseClaimsJws(token)  // Parse the JWT string
                    .getBody();

            return !claims.getExpiration().before(new Date());  // Token is expired

        } catch (ExpiredJwtException ex) {
            log.info("JWT token is expired");
            return false;
        } catch (JwtException | IllegalArgumentException ex) {
            // Handle any other issues with the token (signature validation, malformed token, etc.)
            log.info("JWT token is invalid: {}", ex.getMessage());
            return false;
        }
    }
}
