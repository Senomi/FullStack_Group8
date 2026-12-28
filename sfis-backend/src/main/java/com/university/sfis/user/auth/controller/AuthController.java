package com.university.sfis.user.auth.controller;

import com.university.sfis.common.dto.ApiResponse;
import com.university.sfis.user.account.dto.UserResponse;
import com.university.sfis.user.auth.dto.AuthResponse;
import com.university.sfis.user.auth.dto.LoginRequest;
import com.university.sfis.user.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Login, current user and account recovery")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login with email and password and receive a JWT")
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Login successful", authService.login(request));
    }

    @Operation(summary = "Return the currently authenticated user")
    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.ok(authService.currentUser());
    }

    @Operation(summary = "Logout the current session")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.ok("Logged out", null);
    }

    // TODO(Member 01): implement the endpoints below.

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword() {
        return notImplemented("change-password");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register() {
        return notImplemented("register");
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<Void>> refreshToken() {
        return notImplemented("refresh-token");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword() {
        return notImplemented("forgot-password");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword() {
        return notImplemented("reset-password");
    }

    private ResponseEntity<ApiResponse<Void>> notImplemented(String endpoint) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(ApiResponse.error(endpoint + " is a placeholder and is not implemented yet"));
    }
}
