package com.api.smartfarm.common.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {
    private int code;
    private String status;
    private String message;
    private Object data;

    public static ApiResponse ok(String message) {
        return new ApiResponse(HttpStatus.OK.value(), HttpStatus.OK.getReasonPhrase(), message, null);
    }

    public static ApiResponse ok(String message, Object data) {
        return new ApiResponse(HttpStatus.OK.value(), HttpStatus.OK.getReasonPhrase(), message, data);
    }

    public static ApiResponse created(String message) {
        return new ApiResponse(HttpStatus.CREATED.value(), HttpStatus.CREATED.getReasonPhrase(), message, null);
    }

    public static ApiResponse created(String message, Object data) {
        return new ApiResponse(HttpStatus.CREATED.value(), HttpStatus.CREATED.getReasonPhrase(), message, data);
    }
}
