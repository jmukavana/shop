package com.jamlech.shop.AuthModule.auth.mapper;

import com.jamlech.shop.AuthModule.auth.response.AuthResponse;
import com.jamlech.shop.AuthModule.user.User;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {
    public AuthResponse toAuthResponse( String accessToken, String refreshToken, String tokenType) {
        return AuthResponse.builder()
//                .id(user.getId())
//                .firstName(user.getFirstName())
//                .lastName(user.getLastName())
//                .phoneNumber(user.getPhoneNumber())
//                .email(user.getEmail())
//                .role(user.getRoles().stream().)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(tokenType)
                .build();
    }
}
