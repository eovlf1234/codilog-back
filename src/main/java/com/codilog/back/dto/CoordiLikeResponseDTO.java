package com.codilog.back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CoordiLikeResponseDTO {
    private boolean liked;
    private int likeCount;
}
