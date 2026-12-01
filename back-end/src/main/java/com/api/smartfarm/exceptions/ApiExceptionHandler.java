package com.api.smartfarm.exceptions;

import com.api.smartfarm.common.constants.Constant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.time.ZoneId;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ExceptionResponse> handleAppException(AppException error) {
        var status = error.getHttpStatus();
        return ResponseEntity.status(status).body(ExceptionResponse.builder()
                .timestamp(LocalDateTime.now(ZoneId.of(Constant.TIMEZONE_VIETNAM)))
                .code(status.value())
                .status(status.getReasonPhrase())
                .message(error.getFormattedMessage())
                .build());
    }
}
