package com.codilog.back.dto;

import lombok.Data;

@Data
public class CoordiDTO {
    private String top;
    private String bottom;
    private String shoes;

    public CoordiDTO() {}
    public CoordiDTO(String top, String bottom, String shoes) {
        this.top = top;
        this.bottom = bottom;
        this.shoes = shoes;
    }
}
