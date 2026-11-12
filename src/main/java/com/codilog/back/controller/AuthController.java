package com.codilog.back.controller;

import com.codilog.back.dto.*;
import com.codilog.back.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class AuthController {

    private final AuthService authService;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody LoginRequestDTO req,
                                                     HttpServletResponse response) {

        LoginResponseDTO token = authService.login(req);

        addCookie(response, "accessToken", token.getAccessToken(), 60 * 60);
        addCookie(response, "refreshToken", token.getRefreshToken(), 60 * 60 * 24);

        return ResponseEntity.ok(new ApiResponse<>(true, "로그인 성공", null));
    }

    // 리프레시 토큰
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<String>> refresh(@CookieValue("refreshToken") String refreshToken,
                                                       HttpServletResponse response) {

        String accessToken = authService.refresh(refreshToken);

        addCookie(response, "accessToken", accessToken, 60 * 60);

        return ResponseEntity.ok(new ApiResponse<>(true, "토큰 재발급", null));

    }

    // 로그아웃
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletResponse response) {

        authService.logout();

        addCookie(response, "accessToken", null, 0);
        addCookie(response, "refreshToken", null, 0);

        return ResponseEntity.ok(new ApiResponse<>(true, "로그아웃 완료", null));
    }

    // 쿠키 유틸
    private void addCookie(HttpServletResponse response, String name, String value, int maxAge) {
        ResponseCookie cookie = ResponseCookie.from(name, value == null ? "" : value)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ofSeconds(maxAge))
                .sameSite(cookieSameSite)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
