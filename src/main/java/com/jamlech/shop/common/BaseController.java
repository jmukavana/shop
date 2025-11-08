package com.jamlech.shop.common;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;


public abstract class BaseController {

    protected <T> ResponseEntity<BaseResponse<T>> ok(T data, String message) {
        return buildResponse(true, data, message, HttpStatus.OK);
    }

    protected <T> ResponseEntity<BaseResponse<T>> created(T data, String message) {
        return buildResponse(true, data, message, HttpStatus.CREATED);
    }

    protected <T> ResponseEntity<BaseResponse<T>> notFound(String message) {
        return buildResponse(false, null, message, HttpStatus.NOT_FOUND);
    }

    protected <T> ResponseEntity<BaseResponse<T>> badRequest(String message) {
        return buildResponse(false, null, message, HttpStatus.BAD_REQUEST);
    }

    protected <T> ResponseEntity<BaseResponse<T>> forbidden(String message) {
        return buildResponse(false, null, message, HttpStatus.FORBIDDEN);
    }

    protected <T> ResponseEntity<BaseResponse<T>> internalError(String message) {
        return buildResponse(false, null, message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    protected <T> ResponseEntity<BaseResponse<T>> noContent(String message) {
        BaseResponse<T> response = BaseResponse.<T>builder()
                .success(true)
                .statusCode(HttpStatus.NO_CONTENT.value())
                .message(message)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }

//    protected ResponseEntity<Void> noContent() {
//        return ResponseEntity.noContent().build();
//    }

    private <T> ResponseEntity<BaseResponse<T>> buildResponse(boolean success, T data, String message, HttpStatus status) {
        BaseResponse<T> response = BaseResponse.<T>builder()
                .success(success)
                .statusCode(status.value())
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(status).body(response);
    }
}
