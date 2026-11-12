package com.codilog.back.controller;

import com.codilog.back.dto.ApiResponse;
import com.codilog.back.dto.ModifiyProfileDTO;
import com.codilog.back.dto.SignUpRequestDTO;
import com.codilog.back.dto.UserResponseDTO;
import com.codilog.back.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    // 회원가입
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> signup(@RequestBody SignUpRequestDTO req) {
        userService.signup(req);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "회원가입이 완료되었습니다.", null));
    }

    // 닉네임 여부 조회(회원가입)
    @GetMapping("/nickname-exists")
    public ResponseEntity<ApiResponse<Boolean>> checkNickname(@RequestParam String nickname) {

        Boolean exists = userService.checkNickname(nickname);

        return ResponseEntity.ok(new ApiResponse<>(true, "닉네임 중복확인", exists));
    }

    // 닉네임 여부 조회(마이페이지)
    @GetMapping("/me/nickname-exists")
    public ResponseEntity<ApiResponse<Boolean>> checkMyNickname(@RequestParam String nickname,
                                                                @AuthenticationPrincipal Long userId) {

        Boolean exists = userService.checkMyNickname(nickname, userId);

        return ResponseEntity.ok(new ApiResponse<>(true, "닉네임 중복확인", exists));
    }

    // 회원정보(내 정보)
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getCurrentUser(@AuthenticationPrincipal Long userId) {

        UserResponseDTO userResponseDTO = userService.getCurrentUser(userId);

        return ResponseEntity.ok(new ApiResponse<>(true, "회원정보", userResponseDTO));
    }

    // 회원정보 수정
    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<Void>> modifyProfile(@AuthenticationPrincipal Long userId,
                                                           @RequestBody ModifiyProfileDTO profile) {

        userService.modifyProfile(userId, profile);

        return ResponseEntity.ok(new ApiResponse<>(true, "회원정보가 수정되었습니다.", null));
    }

    // 비밀번호 수정
    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> modifyPassword(@AuthenticationPrincipal Long userId,
                                                            @RequestBody String password) {

        userService.modifyPassword(userId, password);

        return ResponseEntity.ok(new ApiResponse<>(true, "비밀번호가 변경되었습니다.", null));
    }

    // 회원 탈퇴
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(@AuthenticationPrincipal Long userId
                                                           ) {
        userService.deleteProfile(userId);

        return ResponseEntity.ok(new ApiResponse<>(true, "회원탈퇴 처리되었습니다.", null));
    }
}
