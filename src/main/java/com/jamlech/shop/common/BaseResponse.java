package com.jamlech.shop.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Standard API response wrapper")
public class BaseResponse <T>{

    @Schema(description = "Whether the operation was successful")
    private boolean success;

    @Schema(description = "HTTP status code")
    private int statusCode;

    @Schema(description = "Message providing context for the response")
    private String message;

    @Schema(description = "Actual response data (if any)")
    private T data;

    @Schema(description = "Timestamp of the response creation")
    private Instant timestamp;
    public static <T> BaseResponse<T> success(T data, String message, int statusCode) {
        return BaseResponse.<T>builder()
                .success(true)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    public static <T> BaseResponse<T> error(String message, int statusCode) {
        return BaseResponse.<T>builder()
                .success(false)
                .statusCode(statusCode)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }
}
