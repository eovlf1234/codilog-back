package com.codilog.back.Repository;

import com.codilog.back.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // 닉네임 여부 조회(회원가입)
    boolean existsByNickname(String nickname);
    // 닉네임 여부 조회(마이페이지)
    boolean existsByNicknameAndIdNot(String nickname, Long userId);
    // 아이디 여부 조회
    boolean existsByLoginId(String loginId);
    // 아이디 조회
    Optional<User> findByLoginId(String loginId);
    // 아이디 삭제
    void deleteByLoginId(String loginId);
}
