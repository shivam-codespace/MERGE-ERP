package com.mergeerp.authservice.service.impl;

import com.mergeerp.authservice.dto.request.LoginRequest;
import com.mergeerp.authservice.dto.request.RegisterRequest;
import com.mergeerp.authservice.dto.request.TokenRefreshRequest;
import com.mergeerp.authservice.dto.response.AuthResponse;
import com.mergeerp.authservice.dto.response.MeResponse;
import com.mergeerp.authservice.dto.response.UserDto;
import com.mergeerp.authservice.entity.AuthUser;
import com.mergeerp.authservice.entity.RefreshToken;
import com.mergeerp.authservice.entity.UserRole;
import com.mergeerp.authservice.exception.ResourceAlreadyExistsException;
import com.mergeerp.authservice.exception.TokenInvalidException;
import com.mergeerp.authservice.exception.UnauthorizedException;
import com.mergeerp.authservice.repository.AuthUserRepository;
import com.mergeerp.authservice.repository.RefreshTokenRepository;
import com.mergeerp.authservice.security.JwtTokenProvider;
import com.mergeerp.authservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthUserRepository authUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-token-expiration}")
    private Long refreshTokenExpiration;

    @Value("${jwt.access-token-expiration}")
    private Long accessTokenExpiration;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Validate unique email
        if (authUserRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already registered");
        }

        // Validate password match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        // Build user entity
        AuthUser user = AuthUser.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .schoolId(request.getSchoolId())
                .isActive(true)
                .emailVerified(false)
                .permissions(getDefaultPermissions(request.getRole()))
                .build();

        // Save user
        AuthUser savedUser = authUserRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(savedUser);
        String refreshToken = jwtTokenProvider.generateRefreshToken(savedUser);

        // Save refresh token
        saveRefreshToken(savedUser, refreshToken);

        return buildAuthResponse(savedUser, accessToken, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt: {}", request.getEmail());

        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Get user
        AuthUser user = authUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        // Check if user is active
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        // Save refresh token
        saveRefreshToken(user, refreshToken);

        log.info("User logged in successfully: {}", user.getEmail());
        return buildAuthResponse(user, accessToken, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(TokenRefreshRequest request) {
        log.info("Refreshing token");

        // Find refresh token
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new TokenInvalidException("Refresh token not found"));

        // Check if token is revoked
        if (refreshToken.getRevoked()) {
            throw new TokenInvalidException("Refresh token has been revoked");
        }

        // Check if token is expired
        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new TokenInvalidException("Refresh token has expired");
        }

        // Get user
        AuthUser user = refreshToken.getUser();

        // Generate new tokens
        String newAccessToken = jwtTokenProvider.generateAccessToken(user);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user);

        // Revoke old refresh token
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        // Save new refresh token
        saveRefreshToken(user, newRefreshToken);

        log.info("Token refreshed successfully for user: {}", user.getEmail());
        return buildAuthResponse(user, newAccessToken, newRefreshToken);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        log.info("User logout");

        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new TokenInvalidException("Refresh token not found"));

        token.setRevoked(true);
        refreshTokenRepository.save(token);

        log.info("User logged out successfully");
    }

    @Override
    public MeResponse getCurrentUser(String email) {
        log.info("Getting current user: {}", email);

        AuthUser user = authUserRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        return MeResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatarUrl(user.getAvatarUrl())
                .schoolId(user.getSchoolId())
                .permissions(user.getPermissions())
                .isActive(user.getIsActive())
                .emailVerified(user.getEmailVerified())
                .build();
    }

    private void saveRefreshToken(AuthUser user, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(token)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpiration))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    private AuthResponse buildAuthResponse(AuthUser user, String accessToken, String refreshToken) {
        UserDto userDto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatarUrl(user.getAvatarUrl())
                .schoolId(user.getSchoolId())
                .permissions(user.getPermissions())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(accessTokenExpiration)
                .user(userDto)
                .build();
    }

    private List<String> getDefaultPermissions(UserRole role) {
        return switch (role) {
            case SUPERADMIN -> Arrays.asList("*");
            case ADMIN -> Arrays.asList(
                    "dashboard:view", "users:view", "users:create", "users:edit",
                    "students:view", "students:create", "students:edit", "students:delete",
                    "attendance:view", "attendance:mark", "exams:view", "exams:create",
                    "fees:view", "fees:collect", "reports:view", "settings:view"
            );
            case TEACHER -> Arrays.asList(
                    "dashboard:view", "students:view", "attendance:view", "attendance:mark",
                    "exams:view", "exams:marks"
            );
            case STUDENT -> Arrays.asList(
                    "dashboard:view", "attendance:view", "exams:view", "fees:view"
            );
            case PARENT -> Arrays.asList(
                    "dashboard:view", "attendance:view", "exams:view", "fees:view"
            );
            case ACCOUNTANT -> Arrays.asList(
                    "dashboard:view", "fees:view", "fees:collect", "reports:view"
            );
            case LIBRARIAN -> Arrays.asList(
                    "dashboard:view", "library:view", "library:manage"
            );
            default -> new ArrayList<>();
        };
    }
}
