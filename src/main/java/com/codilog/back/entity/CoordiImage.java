package com.codilog.back.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name="coordi_images")
public class CoordiImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // coordi 아이디
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coordi_id", nullable = false)
    private Coordi coordi;

    // 이미지 주소
    @Column(nullable = false)
    private String imageUrl;

    @Column(name="public_id")
    private String publicId;

    // 이미지 순서
    @Column(nullable = false)
    private Integer imageOrder;

    @Builder
    public CoordiImage(Coordi coordi, String imageUrl, String publicId, Integer imageOrder) {
        this.coordi = coordi;
        this.imageUrl = imageUrl;
        this.publicId = publicId;
        this.imageOrder = imageOrder;
    }

    public void setCoordi(Coordi coordi) {
        this.coordi = coordi;
    }

    public void updateImageOrder(int imageOrder) {
        this.imageOrder = imageOrder;
    }

}
