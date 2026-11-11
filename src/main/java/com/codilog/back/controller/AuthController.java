package com.codilog.back.controller;

import com.codilog.back.dto.*;
import com.codilog.back.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class AuthController {

    private final AuthService authService;

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody LoginRequestDTO req,
                                                     HttpServletResponse response) {

        LoginResponseDTO token = authService.login(req);

        Cookie accessCookie = createCookie("accessToken", token.getAccessToken(), 60);
        Cookie refreshCookie = createCookie("refreshToken", token.getRefreshToken(), 60 * 60 * 24 * 7);

        response.addCookie(accessCookie);
        response.addCookie(refreshCookie);

        return ResponseEntity.ok(new ApiResponse<>(true, "로그인 성공", null));
    }

    // 리프레시 토큰
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<String>> refresh(@CookieValue("refreshToken") String refreshToken,
                                                       HttpServletResponse response) {

        String accessToken = authService.refresh(refreshToken);

        Cookie accessCookie = createCookie("accessToken", accessToken, 60);

        response.addCookie(accessCookie);

        return ResponseEntity.ok(new ApiResponse<>(true, "토큰 재발급", null));

    }

    // 로그아웃
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletResponse response) {

        authService.logout();

        Cookie accessCookie = createCookie("accessToken", null, 0);
        Cookie refreshCookie = createCookie("refreshToken", null, 0);

        response.addCookie(accessCookie);
        response.addCookie(refreshCookie);

        return ResponseEntity.ok(new ApiResponse<>(true, "로그아웃 완료", null));
    }

    // 쿠키 유틸
    private Cookie createCookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);

        return cookie;
    }
}
