package com.jamlech.shop.AuthModule.auth;

import com.jamlech.shop.AuthModule.auth.request.AuthRequest;
import com.jamlech.shop.AuthModule.auth.request.RefreshRequest;
import com.jamlech.shop.AuthModule.auth.request.RegisterRequest;
import com.jamlech.shop.AuthModule.auth.response.AuthResponse;

public interface AuthService {

    AuthResponse login(AuthRequest request);
    void register(RegisterRequest request);
    AuthResponse refresh(RefreshRequest request);
}
