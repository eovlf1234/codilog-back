package com.codilog.back.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CoordiCommentResponseDTO {
    private Long commentId;
    private String nickname;
    private String content;
    private LocalDateTime createdAt;
}
