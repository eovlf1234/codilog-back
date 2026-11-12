package com.codilog.back.service;

import com.codilog.back.Repository.UserRepository;
import com.codilog.back.dto.ModifiyProfileDTO;
import com.codilog.back.dto.SignUpRequestDTO;
import com.codilog.back.dto.UserResponseDTO;
import com.codilog.back.entity.User;
import com.codilog.back.exception.CustomException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CoordiService coordiService;

    // 회원가입
    @Transactional
    public void signup(SignUpRequestDTO req) {

        try {
            if(userRepository.existsByLoginId(req.getLoginId())) {
                throw new CustomException("이미 사용중인 아이디입니다.");
            }

            if(userRepository.existsByNickname(req.getNickname())) {
                throw new CustomException("이미 사용중인 닉네임입니다.");
            }

            User user = User.builder()
                    .loginId(req.getLoginId())
                    .password(passwordEncoder.encode(req.getPassword()))
                    .nickname(req.getNickname())
                    .gender(req.getGender())
                    .birthYear(req.getBirthYear())
                    .region(req.getRegion())
                    .build();


            userRepository.save(user);

        } catch(Exception e) {
            throw new CustomException("회원가입에 실패하였습니다.");
        }


    }

    // 닉네임 중복체크(회원가입) 조회
    @Transactional(readOnly = true)
    public Boolean checkNickname(String nickname) {
        return userRepository.existsByNickname(nickname);
    }

    // 닉네임 중복체크(마이페이지) 조회
    @Transactional(readOnly = true)
    public Boolean checkMyNickname(String nickname, Long userId) {
        return userRepository.existsByNicknameAndIdNot(nickname, userId);
    }

    // 회원정보(내 정보) 조회
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(Long userId) {

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new CustomException("사용자를 찾을 수 없습니다."));

            return new UserResponseDTO(
                    user.getNickname(),
                    user.getGender(),
                    user.getBirthYear(),
                    user.getRegion());

        } catch(Exception e) {
            throw new CustomException("사용자 정보를 불러오는데 실패하였습니다.");
        }

    }

    // 회원정보 수정
    @Transactional
    public void modifyProfile(Long userId, ModifiyProfileDTO data) {

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new CustomException("사용자를 찾을 수 없습니다."));

            user.updateProfile(
                    data.getNickname(),
                    data.getGender(),
                    data.getBirthYear(),
                    data.getRegion()
            );

        } catch(Exception e) {
            throw new CustomException("프로필 수정에 실패하였습니다.");
        }


    }

    // 비밀번호 수정
    @Transactional
    public void modifyPassword(Long userId, String password) {

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new CustomException("사용자를 찾을 수 없습니다."));

            user.updatePassword(passwordEncoder.encode(password));

        } catch(Exception e) {
            throw new CustomException("비밀번호 변경에 실패하였습니다.");
        }

    }

    // 회원 탈퇴
    @Transactional
    public void deleteProfile(Long userId) {

        try {
            // 게시글 삭제
            coordiService.deleteCoordis(userId);
            // 좋아요, 댓글 수 감소
            coordiService.decreaseLikeAndCommentCount(userId);
            // 회원 삭제
            userRepository.deleteById(userId);
        } catch (Exception e) {
            throw new CustomException("회원탈퇴에 실패하였습니다.");
        }

    }
}
