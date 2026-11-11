package com.codilog.back.entity;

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
@Table(name="coordi")
public class Coordi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 작성자
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 내용
    @Column(nullable = false)
    private String content;

    // 좋아요 수
    @Column(nullable = false)
    private int likeCount = 0;

    // 연관된 좋아요 데이터
    @OneToMany(
            mappedBy = "coordi",
            cascade = CascadeType.REMOVE
    )
    private List<CoordiLike> coordiLikes = new ArrayList<>();

    // 댓글 수
    @Column(nullable = false)
    private int commentCount = 0;

    // 연관된 좋아요 데이터
    @OneToMany(
            mappedBy = "coordi",
            cascade = CascadeType.REMOVE
    )
    private List<CoordiComment> coordiComments = new ArrayList<>();

    // 작성일
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정일
    @Column
    private LocalDateTime updatedAt;

    // coordi_image 관계
    @OneToMany(mappedBy = "coordi", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CoordiImage> images = new ArrayList<>();

    @Builder
    public Coordi(User user, String content) {
        this.user = user;
        this.content = content;
    }

    public void addImage(CoordiImage image) {
        images.add(image);
        image.setCoordi(this);
    }

    // 좋아요 수 증가
    public void increaseLikeCount() {
        this.likeCount++;
    }

    // 좋아요 수 감소
    public void decreaseLikeCount() {
        if(likeCount > 0) {
            this.likeCount--;
        }
    }

    // 댓글 수 증가
    public void increaseCommentCount() {
        this.commentCount++;
    }

    // 내용 업데이트
    public void updateContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }
}
