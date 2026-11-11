package com.codilog.back.exception;

public class GeminiQuotaExceededException extends RuntimeException {
    public GeminiQuotaExceededException() {
        super("Gemini API 사용량 초과");
    }
}
