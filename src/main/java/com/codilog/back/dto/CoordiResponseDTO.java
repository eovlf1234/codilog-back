package com.codilog.back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class CoordiResponseDTO {

    private Long id;
    private String nickName;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean liked;
    private int likeCount;
    private int commentCount;
    private List<String> images;
}