package com.codilog.back.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CoordiEditResponseDTO {
    private String content;
    private List<String> images;
}
