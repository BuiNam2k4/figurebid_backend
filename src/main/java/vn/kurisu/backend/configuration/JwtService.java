package vn.kurisu.backend.configuration;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.function.Function;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import vn.kurisu.backend.constant.TokenType;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    @PostConstruct
    public void validateSecret() {
        if (jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT secret must be at least 32 bytes");
        }
    }

    public String generateAccessToken(UserDetails userDetails) {
        return generateToken(userDetails, TokenType.ACCESS,
                Duration.ofMinutes(jwtProperties.getAccessTokenExpirationMinutes()));
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return generateToken(userDetails, TokenType.REFRESH,
                Duration.ofDays(jwtProperties.getRefreshTokenExpirationDays()));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public TokenType extractTokenType(String token) {
        String tokenType = extractClaim(token, claims -> claims.get("type", String.class));
        return TokenType.valueOf(tokenType);
    }

    public Instant extractExpiration(String token) {
        return extractClaim(token, claims -> claims.getExpiration().toInstant());
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).isBefore(Instant.now());
    }

    public boolean isTokenValid(String token, UserDetails userDetails, TokenType expectedType) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername())
                && extractTokenType(token) == expectedType
                && !isTokenExpired(token);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private String generateToken(UserDetails userDetails, TokenType tokenType, Duration duration) {
        Instant now = Instant.now();
        Instant expiry = now.plus(duration);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("type", tokenType.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSigningKey())
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}