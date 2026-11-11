package com.codilog.back.Repository;

import com.codilog.back.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // 토큰 조회
    Optional<RefreshToken> findByRefreshToken(String token);

    // 아이디로 토큰 조회
    Optional<RefreshToken> findByUser_Id(Long id);

    // 토큰 삭제
    void deleteByUser_Id(Long id);
}
