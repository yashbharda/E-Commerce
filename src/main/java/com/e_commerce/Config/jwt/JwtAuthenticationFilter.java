package com.e_commerce.Config.jwt;

import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Entity.User;
import com.e_commerce.Repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter implements UserDetailsService
{

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService,UserRepository userRepository)
    {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user= userRepository.findByEmail(username)
                .orElseThrow(()-> new RuntimeException("User not found."));;
        return user;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        try {
            String header = req.getHeader("Authorization");

            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                String username = jwtService.getUsernameFromToken(token);

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails user = loadUserByUsername(username);

                    if (jwtService.validateToken(token, user)) {
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            sendJsonError(res, HttpStatus.BAD_REQUEST, "JWT Token is missing or invalid");
            return;
        } catch (ExpiredJwtException e) {
            logger.warn("JWT Token expired: {}", e.getMessage());
            sendJsonError(res, HttpStatus.UNAUTHORIZED, "JWT Token has expired");
            return;
        } catch (SignatureException e) {
            logger.error("Invalid JWT Signature: {}", e.getMessage());
            sendJsonError(res, HttpStatus.UNAUTHORIZED, "Invalid JWT Signature");
            return;
        } catch (MalformedJwtException e) {
            logger.error("Malformed JWT Token: {}", e.getMessage());
            sendJsonError(res, HttpStatus.BAD_REQUEST, "Malformed JWT Token");
            return;
        } catch (UnsupportedJwtException e) {
            logger.error("Unsupported JWT Token: {}", e.getMessage());
            sendJsonError(res, HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported JWT Token");
            return;
        } catch (UsernameNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            sendJsonError(res, HttpStatus.NOT_FOUND, "User not found");
            return;
        } catch (Exception e) {
            logger.error("Unexpected auth error: {}", e.getMessage());
            sendJsonError(res, HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected authentication error");
            return;
        }

        chain.doFilter(req, res);
    }

    private void sendJsonError(HttpServletResponse response, HttpStatus code, String message) throws IOException {
        response.setStatus(code.value());
        response.setContentType("application/json");
        MessageResponse errorResponse = new MessageResponse(false, code, message);
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    private HttpStatus getHttpStatus(String code) {
        return switch (code) {
            case "BAD_REQUEST" -> HttpStatus.BAD_REQUEST;
            case "UNAUTHORIZED" -> HttpStatus.UNAUTHORIZED;
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "UNSUPPORTED_MEDIA_TYPE" -> HttpStatus.UNSUPPORTED_MEDIA_TYPE;
            case "INTERNAL_SERVER_ERROR" -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
