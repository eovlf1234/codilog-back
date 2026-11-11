package com.codilog.back.dto;

import com.codilog.back.enums.Gender;
import lombok.Data;

@Data
public class ModifiyProfileDTO {
    private String nickname;
    private Gender gender;
    private Integer birthYear;
    private String region;
}
