package au.edu.ardc.rla.security;

import au.edu.ardc.rla.service.JwtService;
import au.edu.ardc.rla.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(JwtInterceptor.class);

    private final JwtService jwtService;

    public JwtInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        try {
            // Check Redis availability
            if (!jwtService.isRedisAvailable()) {
                logger.error("Redis unavailable, skipping token validation.");
                return ResponseUtil.respondWithError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Service temporarily unavailable.");
            }

            // Check for Authorization header
            String authorizationHeader = request.getHeader("Authorization");

            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseUtil.respondWithError(response, HttpStatus.UNAUTHORIZED, "Missing or Invalid Authorization Header");
            }

            // Extract token
            String jwtToken = authorizationHeader.substring(7);

            // Validate token and revocation
            if (!jwtService.validateToken(jwtToken) || jwtService.isTokenRevokedOrDeleted(jwtToken)) {
                return ResponseUtil.respondWithError(response, HttpStatus.UNAUTHORIZED, "The JWT Token is either expired, invalid or revoked.");
            }

        } catch (Exception e) {
            logger.error("Internal server error occurred: {}", e.getMessage());
            return ResponseUtil.respondWithError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        }

        return true;
    }

}