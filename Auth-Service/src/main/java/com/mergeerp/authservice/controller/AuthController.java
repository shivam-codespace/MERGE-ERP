package com.mergeerp.authservice.controller;

import com.mergeerp.authservice.dto.request.LoginRequest;
import com.mergeerp.authservice.dto.request.RegisterRequest;
import com.mergeerp.authservice.dto.request.TokenRefreshRequest;
import com.mergeerp.authservice.dto.response.AuthResponse;
import com.mergeerp.authservice.dto.response.MeResponse;
import com.mergeerp.authservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(
            summary = "Register a new user",
            description = "Create a new user account with role-based permissions"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "User registered successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                      "expiresIn": 900000,
                                      "user": {
                                        "id": "550e8400-e29b-41d4-a716-446655440000",
                                        "email": "admin@greenwood.edu",
                                        "role": "ADMIN",
                                        "firstName": "John",
                                        "lastName": "Anderson",
                                        "avatarUrl": null,
                                        "schoolId": "550e8400-e29b-41d4-a716-446655440001",
                                        "permissions": ["dashboard:view", "students:view", "students:create"]
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "User registration details",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                              "email": "admin@greenwood.edu",
                              "password": "password123",
                              "confirmPassword": "password123",
                              "firstName": "John",
                              "lastName": "Anderson",
                              "role": "ADMIN",
                              "schoolId": "550e8400-e29b-41d4-a716-446655440001"
                            }
                            """)
            )
    )
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(
            summary = "User login",
            description = "Authenticate user and return JWT tokens"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Login successful",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                      "expiresIn": 900000,
                                      "user": {
                                        "id": "550e8400-e29b-41d4-a716-446655440000",
                                        "email": "admin@greenwood.edu",
                                        "role": "ADMIN",
                                        "firstName": "John",
                                        "lastName": "Anderson",
                                        "avatarUrl": null,
                                        "schoolId": "550e8400-e29b-41d4-a716-446655440001",
                                        "permissions": ["dashboard:view", "students:view"]
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Login credentials",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                              "email": "admin@greenwood.edu",
                              "password": "password123",
                              "rememberMe": false
                            }
                            """)
            )
    )
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    @Operation(
            summary = "Refresh access token",
            description = "Get a new access token using refresh token"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Token refreshed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Refresh token",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                              "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            }
                            """)
            )
    )
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(
            summary = "User logout",
            description = "Revoke refresh token and logout user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful"),
            @ApiResponse(responseCode = "401", description = "Invalid refresh token")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Refresh token to revoke",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                              "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                            }
                            """)
            )
    )
    public ResponseEntity<String> logout(@Valid @RequestBody TokenRefreshRequest request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.ok("Logout successful");
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get current user",
            description = "Get authenticated user information"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "User information retrieved",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = MeResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": "550e8400-e29b-41d4-a716-446655440000",
                                      "email": "admin@greenwood.edu",
                                      "role": "ADMIN",
                                      "firstName": "John",
                                      "lastName": "Anderson",
                                      "avatarUrl": null,
                                      "schoolId": "550e8400-e29b-41d4-a716-446655440001",
                                      "permissions": ["dashboard:view", "students:view"],
                                      "isActive": true,
                                      "emailVerified": false
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MeResponse> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        MeResponse response = authService.getCurrentUser(email);
        return ResponseEntity.ok(response);
    }
}
