package au.edu.ardc.rla.service;

import au.edu.ardc.rla.exception.RedisConnectionException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);

    @Value("${jwt.secret}")
    private String SECRET_KEY;

    private final RedisService redisService;

    public JwtService(RedisService redisService) {
        this.redisService = redisService;
        logger.info("redisService == " + this.redisService);
    }

    // Validate the JWT Token
    public boolean validateToken(String token) {
        try {
            // Extract claims to get the email ID
            Claims claims = extractClaims(token);
            String emailId = claims.getSubject();

            // Check if the token matches the one stored in Redis for this email ID
            String storedToken = redisService.getKey(emailId);
            if (storedToken == null || !storedToken.equals(token)) {
                // Token is either expired, revoked, or not matching the stored token
                return false;
            }

            // Validate the token signature and expiry
            Jwts.parser()
                    .setSigningKey(SECRET_KEY.getBytes())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (RedisConnectionException e) {
            logger.error("Redis connection failed: {}", e.getMessage());
            throw new RuntimeException(e);
        } catch (Exception e) {
            logger.error("Exception inside validateToken: {}", e.getMessage());
            return false;
        }
    }

    // Extract Claims from the JWT Token
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Method to check if token is revoked or deleted
    public boolean isTokenRevokedOrDeleted(String token) {
        try {
            // Extract the email ID (subject) from the token's claims
            Claims claims = extractClaims(token);
            String emailId = claims.getSubject();

            // Get the stored token from Redis using the email ID
            String storedToken = redisService.getKey(emailId);

            // If the token is not found in Redis or doesn't match the provided token, we consider it revoked or deleted
            return storedToken == null || !storedToken.equals(token);
        } catch (RedisConnectionException e) {
            logger.error("Redis connection failed: {}", e.getMessage());
            throw new RuntimeException(e);
        } catch (Exception e) {
            logger.error("Exception inside isTokenRevokedOrDeleted: {}", e.getMessage());
            return true;
        }
    }

    public boolean isRedisAvailable() {
        return redisService.isAvailable();
    }
}