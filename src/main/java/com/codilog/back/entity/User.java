package com.codilog.back.entity;

import com.codilog.back.enums.Gender;
import com.codilog.back.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name ="users")
public class User {
    // 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 아이디
    @Column(nullable = false, unique = true)
    private String loginId;

    // 비밀번호
    @Column(nullable = false)
    private String password;

    // 닉네임
    @Column(nullable = false, unique = true)
    private String nickname;

    // 성별
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    // 출생년도
    @Column(name = "birthyear", nullable = false)
    private Integer birthYear;

    // 지역
    @Column(nullable = false)
    private String region;

    // 생성일
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // 수정일
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // 상태
    @Enumerated(EnumType.STRING)
    @Column
    private UserStatus status = UserStatus.ACTIVE;

    // 연관된 토큰 데이터
    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.REMOVE
    )
    private List<RefreshToken> userRefreshToken = new ArrayList<>();

    // 연관된 좋아요 데이터
    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.REMOVE
    )
    private List<CoordiLike> userLikes = new ArrayList<>();

    // 연관된 댓글 데이터
    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.REMOVE
    )
    private List<CoordiComment> userComments = new ArrayList<>();

    // 연관된 게시글 데이터
    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.REMOVE
    )
    private List<Coordi> userCoordi = new ArrayList<>();

    @Builder
    public User(String loginId, String password, String nickname, Gender gender, Integer birthYear, String region) {
        this.loginId = loginId;
        this.password = password;
        this.nickname = nickname;
        this.gender = gender;
        this.birthYear = birthYear;
        this.region = region;
    }

    public void updateProfile(String nickname, Gender gender, Integer birthYear, String region) {
        this.nickname = nickname;
        this.gender = gender;
        this.birthYear = birthYear;
        this.region = region;
    }

    public void updatePassword(String password) {
        this.password = password;
    }
}
