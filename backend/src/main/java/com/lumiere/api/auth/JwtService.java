package com.lumiere.api.auth;

import com.lumiere.api.auth.exception.InvalidTokenException;
import com.lumiere.api.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;

@Service
public class JwtService {

    private final SecretKey accessTokenKey;
    private final long accessTokenTtlMinutes;
    private final long refreshTokenTtlDays;
    private final String issuer;
    private final SecureRandom secureRandom = new SecureRandom();

    public JwtService(
            @Value("${lumiere.security.jwt.access-token-secret}") String accessTokenSecret,
            @Value("${lumiere.security.jwt.access-token-ttl-minutes}") long accessTokenTtlMinutes,
            @Value("${lumiere.security.jwt.refresh-token-ttl-days}") long refreshTokenTtlDays,
            @Value("${lumiere.security.jwt.issuer}") String issuer
    ) {
        this.accessTokenKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(accessTokenSecret));
        this.accessTokenTtlMinutes = accessTokenTtlMinutes;
        this.refreshTokenTtlDays = refreshTokenTtlDays;
        this.issuer = issuer;
    }

    public IssuedAccessToken generateAccessToken(User user) {
        Date now = new Date();
        Date expiry = Date.from(now.toInstant().plus(Duration.ofMinutes(accessTokenTtlMinutes)));

        String token = Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(accessTokenKey, Jwts.SIG.HS256)
                .compact();

        return new IssuedAccessToken(token, Duration.ofMinutes(accessTokenTtlMinutes).toSeconds());
    }

    public IssuedRefreshToken generateRefreshToken(User user) {
        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String tokenHash = hashRefreshToken(rawToken);
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(refreshTokenTtlDays);
        return new IssuedRefreshToken(rawToken, tokenHash, expiresAt);
    }

    public Claims parseAccessToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(accessTokenKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid or expired access token.");
        }
    }

    public String hashRefreshToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available.", e);
        }
    }

    public record IssuedAccessToken(String token, long expiresInSeconds) {
    }

    public record IssuedRefreshToken(String rawToken, String tokenHash, OffsetDateTime expiresAt) {
    }
}
