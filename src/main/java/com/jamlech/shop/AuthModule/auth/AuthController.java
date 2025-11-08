package com.jamlech.shop.AuthModule.auth;

import com.jamlech.shop.AuthModule.auth.request.AuthRequest;
import com.jamlech.shop.AuthModule.auth.request.RefreshRequest;
import com.jamlech.shop.AuthModule.auth.request.RegisterRequest;
import com.jamlech.shop.AuthModule.auth.response.AuthResponse;
import com.jamlech.shop.common.BaseController;
import com.jamlech.shop.common.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user login, registration, and token refresh")
public class AuthController extends BaseController {

    private final AuthService authService;

    // 🔑 LOGIN
    @PostMapping("/login")
    @Operation(summary = "Authenticate user and return JWT tokens")
    public ResponseEntity<BaseResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        AuthResponse response = authService.login(request);
        return ok(response, "Login successful");
    }

    // 🧾 REGISTER
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<BaseResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return created(null, "User registered successfully");
    }

    // 🔁 REFRESH TOKEN
    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT token using a valid refresh token")
    public ResponseEntity<BaseResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        AuthResponse response = authService.refresh(request);
        return ok(response, "Token refreshed successfully");
    }
}