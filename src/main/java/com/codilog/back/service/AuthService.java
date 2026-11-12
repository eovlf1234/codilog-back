package com.codilog.back.service;

import com.codilog.back.Repository.RefreshTokenRepository;
import com.codilog.back.Repository.UserRepository;
import com.codilog.back.dto.LoginRequestDTO;
import com.codilog.back.dto.LoginResponseDTO;
import com.codilog.back.dto.SignUpRequestDTO;
import com.codilog.back.entity.RefreshToken;
import com.codilog.back.entity.User;
import com.codilog.back.exception.CustomException;
import com.codilog.back.jwt.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // 로그인
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO req) {

        User user = userRepository.findByLoginId(req.getLoginId())
                .orElseThrow(() -> new CustomException("존재하지 않는 아이디입니다."));


        if(!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new CustomException("비밀번호가 일치하지 않습니다.");
        }


        Long id = user.getId();


        String accessToken = jwtUtil.createAccessToken(id);
        String refreshToken = jwtUtil.createRefreshToken(id);


        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .user(user)
                .refreshToken(refreshToken)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build();


        refreshTokenRepository.save(refreshTokenEntity);


        return new LoginResponseDTO(accessToken, refreshToken);
    }


    // 토큰 재발급(리프레시 토큰)
    @Transactional
    public String refresh(String refreshToken) {

        if(!jwtUtil.validateToken(refreshToken)) {
            throw new CustomException("유효하지 않는 Refresh Token입니다.");
        }


        Long id = jwtUtil.getId(refreshToken);


        RefreshToken token = refreshTokenRepository.findByUser_Id(id)
                .orElseThrow(() -> new CustomException("Refresh Token이 존재하지 않습니다."));


        if(!token.getRefreshToken().equals(refreshToken)) {
            throw new CustomException("Refresh Token이 다릅니다.");
        }


        if(token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new CustomException("Refresh Token 만료");
        }


        return jwtUtil.createAccessToken(id);
    }


    // 로그아웃
    @Transactional
    public void logout() {

        try{
            Long id = (Long) SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getPrincipal();

            refreshTokenRepository.deleteByUser_Id(id);

        } catch(Exception e) {
            throw new CustomException("로그아웃에 실패하였습니다.");
        }
    }
}