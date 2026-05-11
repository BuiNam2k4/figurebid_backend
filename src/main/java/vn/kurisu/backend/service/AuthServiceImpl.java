package vn.kurisu.backend.service;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.kurisu.backend.dto.AuthRequest;
import vn.kurisu.backend.dto.AuthResponse;
import vn.kurisu.backend.dto.RegisterRequest;
import vn.kurisu.backend.dto.TokenRefreshRequest;
import vn.kurisu.backend.entity.RefreshToken;
import vn.kurisu.backend.repository.RefreshTokenRepository;
import vn.kurisu.backend.exception.BusinessLogicException;
import vn.kurisu.backend.exception.UnauthorizedException;
import vn.kurisu.backend.configuration.JwtService;
import vn.kurisu.backend.constant.TokenType;
import vn.kurisu.backend.entity.Role;
import vn.kurisu.backend.entity.User;
import vn.kurisu.backend.repository.RoleRepository;
import vn.kurisu.backend.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        String username = normalizeRequired(request.getUsername(), "Username");
        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByUsername(username)) {
            throw new BusinessLogicException("Username is already taken");
        }

        if (userRepository.existsByEmail(email)) {
            throw new BusinessLogicException("Email is already registered");
        }

        Role defaultRole = resolveOrCreateRole("USER");

        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .roles(new LinkedHashSet<>(List.of(defaultRole)))
                .build();

        User savedUser = userRepository.save(user);
        return issueTokens(savedUser);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        String identifier = normalizeRequired(request.getIdentifier(), "Identifier");

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, request.getPassword())
            );
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Invalid username/email or password");
        }

        User user = userRepository.findByUsernameOrEmail(identifier, identifier)
                .or(() -> userRepository.findByUsernameOrEmail(identifier, normalizeEmail(identifier)))
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        revokeAllActiveRefreshTokens(user.getId());
        return issueTokens(user);
    }

    @Override
    public AuthResponse refreshToken(TokenRefreshRequest request) {
        RefreshToken persistedToken = refreshTokenRepository.findByTokenAndRevokedFalse(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (persistedToken.getExpiresAt().isBefore(Instant.now())) {
            persistedToken.setRevoked(true);
            refreshTokenRepository.save(persistedToken);
            throw new UnauthorizedException("Refresh token has expired");
        }

        User user = persistedToken.getUser();
        try {
            if (!jwtService.isTokenValid(request.getRefreshToken(), user, TokenType.REFRESH)) {
                persistedToken.setRevoked(true);
                refreshTokenRepository.save(persistedToken);
                throw new UnauthorizedException("Refresh token is not valid");
            }
        } catch (RuntimeException ex) {
            persistedToken.setRevoked(true);
            refreshTokenRepository.save(persistedToken);
            throw new UnauthorizedException("Refresh token is malformed or expired");
        }

        persistedToken.setRevoked(true);
        refreshTokenRepository.save(persistedToken);
        return issueTokens(user);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        Instant accessTokenExpiresAt = jwtService.extractExpiration(accessToken);
        Instant refreshTokenExpiresAt = jwtService.extractExpiration(refreshToken);

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(refreshTokenExpiresAt)
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

    List<String> roleNames = user.getRoles().stream()
        .map(Role::getName)
        .map(name -> name.toUpperCase(Locale.ROOT))
        .sorted()
        .toList();

    String primaryRole = roleNames.isEmpty() ? "USER" : roleNames.get(0);

        return AuthResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiresAt(accessTokenExpiresAt)
                .refreshTokenExpiresAt(refreshTokenExpiresAt)
                .userId(user.getId())
        .username(user.getUsername())
                .email(user.getEmail())
        .avatarUrl(user.getAvatarUrl())
        .fullName(user.getUsername())
        .role(primaryRole)
        .roles(roleNames)
                .build();
    }

    private void revokeAllActiveRefreshTokens(Long userId) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findAllByUserIdAndRevokedFalse(userId);
        if (activeTokens.isEmpty()) {
            return;
        }

        activeTokens.forEach(token -> token.setRevoked(true));
        refreshTokenRepository.saveAll(activeTokens);

        log.debug("Revoked {} active refresh token(s) for userId={}", activeTokens.size(), userId);
    }

    private Role resolveOrCreateRole(String roleName) {
        return roleRepository.findByNameIgnoreCase(roleName)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(roleName.toUpperCase(Locale.ROOT))
                        .description("System role: " + roleName.toUpperCase(Locale.ROOT))
                        .build()));
    }

    private String normalizeEmail(String email) {
        return normalizeRequired(email, "Email").toLowerCase(Locale.ROOT);
    }

    private String normalizeRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessLogicException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}