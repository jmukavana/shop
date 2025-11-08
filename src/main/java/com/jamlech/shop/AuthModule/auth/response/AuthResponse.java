package com.jamlech.shop.AuthModule.auth.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AuthResponse {
//    private String id;
//    private String firstName;
//    private String lastName;
//    private String email;
//    private String phoneNumber;
//    private String role;
    @JsonProperty("access_token")
    private String accessToken;
    @JsonProperty("refresh_token")
    private String refreshToken;
    @JsonProperty("token_type")
    private String tokenType;

}
