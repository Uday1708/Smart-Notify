package com.smartnotify.gateway.controller;

import com.smartnotify.gateway.dto.AuthRequest;
import com.smartnotify.gateway.dto.AuthResponse;
import com.smartnotify.gateway.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public Mono<ResponseEntity<AuthResponse>> login(@RequestBody AuthRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        String role = null;

        if ("admin".equals(username) && "admin123".equals(password)) {
            role = "ADMIN";
        } else if ("user1".equals(username) && "pass123".equals(password)) {
            role = "USER";
        }

        if (role != null) {
            String token = jwtUtils.generateToken(username, role);
            return Mono.just(ResponseEntity.ok(new AuthResponse(token, jwtUtils.getExpirationTimeInSeconds())));
        }

        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<AuthResponse>> refresh(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            var claims = jwtUtils.validateTokenAndGetClaims(token);
            if (claims != null) {
                String newToken = jwtUtils.generateToken(claims.getSubject(), claims.get("role", String.class));
                return Mono.just(ResponseEntity.ok(new AuthResponse(newToken, jwtUtils.getExpirationTimeInSeconds())));
            }
        }
        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
