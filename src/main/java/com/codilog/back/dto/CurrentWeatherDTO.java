package com.codilog.back.dto;

import lombok.Getter;

@Getter
public class CurrentWeatherDTO {
    private final double temp;
    private final int reh;
    private final int pty;
    private final double rn1;
    private Double maxTemp;
    private Double minTemp;
    private String weather;

    @Override
    public String toString() {
        return "temp : " + temp + " | "
                + "reh : " + reh + " | "
                + "pty : " + pty + " | "
                + "rn1 : " + rn1 + " | "
                + "maxTemp : " + maxTemp + " | "
                + "minTemp : " + minTemp + " | "
                + "weather : " + weather;
    }

    public CurrentWeatherDTO(double temp, int reh, int pty, double rn1) {
        this.temp = temp;
        this.reh = reh;
        this.pty = pty;
        this.rn1 = rn1;
    }

    public void setMaxTemp(Double maxTemp) {
        this.maxTemp = maxTemp;
    }
    public void setMinTemp(Double minTemp) {
        this.minTemp = minTemp;
    }
    public void setWeather(String weather) {
        this.weather = weather;
    }
}
