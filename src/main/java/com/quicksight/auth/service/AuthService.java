package com.quicksight.auth.service;

import com.quicksight.config.JwtService;
import com.quicksight.auth.dto.AuthRequest;
import com.quicksight.auth.dto.AuthResponse;
import com.quicksight.auth.entity.Role;
import com.quicksight.auth.entity.User;
import com.quicksight.auth.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private final Set<String> blacklistedTokens = Collections.synchronizedSet(new HashSet<>());
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public AuthResponse authenticate(AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());

            User user = userRepository.findByEmailAndIsDeletedFalse(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("User not found"));

            String accessToken = jwtService.generateToken(userDetails);

            log.info("User authenticated successfully: {}", request.getEmail());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .tokenType("Bearer")
                    .expiresIn(String.valueOf(jwtExpiration / 1000))
                    .userEmail(user.getEmail())
                    .userRole(user.getRole())
                    .userName(user.getUsername())
                    .build();

        } catch (Exception e) {
            log.error("Authentication failed for user: {}", request.getEmail(), e);
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    public boolean validateToken(String token) {
        try {
            if (blacklistedTokens.contains(token)) {
                log.warn("Attempt to use blacklisted token.");
                return false;
            }

            String username = jwtService.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            return jwtService.isTokenValid(token, userDetails);
        } catch (Exception e) {
            log.error("Token validation failed", e);
            return false;
        }
    }

    public String extractUsernameFromToken(String token) {
        return jwtService.extractUsername(token);
    }

    public void blacklistToken(String token) {
        blacklistedTokens.add(token);
        Date expirationDate = jwtService.extractExpiration(token);
        long delay = expirationDate.getTime() - System.currentTimeMillis();

        if (delay > 0) {
            scheduler.schedule(() -> {
                blacklistedTokens.remove(token);
                log.info("Blacklisted token expired and removed: {}", token);
            }, delay, TimeUnit.MILLISECONDS);
        } else {
            blacklistedTokens.remove(token);
        }
        log.info("Token blacklisted: {}", token);
    }
}