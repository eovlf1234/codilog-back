package com.codilog.back.exception;

import com.codilog.back.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    // 커스텀 오류
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<Void>> handleCustom(CustomException e) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, e.getMessage(), null));
    }

    // 서버 오류
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {

        log.error("서버 오류 발생", e);

        return ResponseEntity.internalServerError()
                .body(new ApiResponse<>(false, "서버 오류가 발생했습니다", null));
    }

    // 제미나이 토큰 오류
    @ExceptionHandler(GeminiQuotaExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleGeminiQuotaExceeded(GeminiQuotaExceededException e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ApiResponse<>(false, e.getMessage(), null));
    }
}
