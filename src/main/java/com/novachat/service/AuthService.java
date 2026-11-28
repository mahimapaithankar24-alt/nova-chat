package com.novachat.service;

import com.novachat.dto.AuthDtos.*;
import com.novachat.entity.User;
import com.novachat.exception.ApiException;
import com.novachat.repository.UserRepository;
import com.novachat.security.JwtService;
import com.novachat.security.JwtService.TokenType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw ApiException.badRequest("That email is already registered");
        }
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName().trim())
                .build());
        return tokensFor(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalize(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        return tokensFor(userRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password")));
    }

    public AuthResponse refresh(String refreshToken) {
        Long userId = jwtService.verify(refreshToken, TokenType.REFRESH)
                .orElseThrow(() -> ApiException.unauthorized("Refresh token is invalid or expired"));
        return tokensFor(userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("User no longer exists")));
    }

    public UserResponse me(Long userId) {
        return userRepository.findById(userId).map(AuthService::toResponse)
                .orElseThrow(() -> ApiException.unauthorized("User no longer exists"));
    }

    private AuthResponse tokensFor(User user) {
        return new AuthResponse(
                jwtService.issue(user.getId(), TokenType.ACCESS),
                jwtService.issue(user.getId(), TokenType.REFRESH),
                toResponse(user));
    }

    private static UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName());
    }

    private static String normalize(String email) {
        return email.toLowerCase().trim();
    }
}
