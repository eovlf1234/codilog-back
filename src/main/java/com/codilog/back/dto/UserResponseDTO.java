package com.codilog.back.dto;

import com.codilog.back.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {
    private String nickname;
    private Gender gender;
    private Integer birthYear;
    private String region;
}
