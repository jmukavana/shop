package com.jamlech.shop.AuthModule.auth.request;

import lombok.Builder;
import lombok.Data;

@Data

public class RefreshRequest {
    private  String refreshToken;
}
