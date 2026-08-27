package com.lumiere.api.auth;

import com.lumiere.api.auth.dto.AuthResponse;
import com.lumiere.api.auth.dto.LoginRequest;
import com.lumiere.api.auth.dto.RefreshRequest;
import com.lumiere.api.auth.dto.RegisterRequest;
import com.lumiere.api.auth.dto.UserSummary;
import com.lumiere.api.auth.exception.EmailAlreadyExistsException;
import com.lumiere.api.auth.exception.InvalidTokenException;
import com.lumiere.api.auth.token.RefreshToken;
import com.lumiere.api.auth.token.RefreshTokenRepository;
import com.lumiere.api.user.Role;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password.";

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new EmailAlreadyExistsException("An account with this email already exists.");
        }

        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .role(Role.CUSTOMER)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException(INVALID_CREDENTIALS_MESSAGE);
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String tokenHash = jwtService.hashRefreshToken(request.refreshToken());

        RefreshToken existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired refresh token."));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new InvalidTokenException("Invalid or expired refresh token.");
        }

        User user = userRepository.findById(existing.getUserId())
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired refresh token."));

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        return issueTokens(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String tokenHash = jwtService.hashRefreshToken(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    private AuthResponse issueTokens(User user) {
        JwtService.IssuedAccessToken accessToken = jwtService.generateAccessToken(user);
        JwtService.IssuedRefreshToken refreshToken = jwtService.generateRefreshToken(user);

        refreshTokenRepository.save(RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(refreshToken.tokenHash())
                .expiresAt(refreshToken.expiresAt())
                .revoked(false)
                .build());

        return new AuthResponse(
                accessToken.token(),
                refreshToken.rawToken(),
                accessToken.expiresInSeconds(),
                toSummary(user)
        );
    }

    private UserSummary toSummary(User user) {
        return new UserSummary(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().name()
        );
    }
}
