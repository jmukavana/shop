package com.jamlech.shop.AuthModule.security;

import com.jamlech.shop.AuthModule.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.security.PrivateKey;
import java.util.Arrays;

@Component
public class SecurityUtils {
    public String[] PUBLIC_URLS={
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh",
            "/v2/api-docs",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui/**",
            "/webjars/**",
            "/swagger-ui.html"
    };
    public boolean isPublicPath(String requestPath) {
        return Arrays.stream(PUBLIC_URLS)
                .anyMatch(requestPath::startsWith);
    }
    public String getUserId(Authentication authentication){
        return  ((User) authentication.getPrincipal()).getId();
    }
    public String  TOKEN_TYPE="token-type";





}
