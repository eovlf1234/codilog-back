package com.codilog.back.dto;

import lombok.Data;

import java.util.*;

@Data
public class ForecastWeatherDTO {
    // date : 날짜
    // temp : 온도
    // sky : 하늘상태(1:맑음 3:구름많음 4:흐림)
    // pty : 강수형태(0:없음 1:비 2:비/눈 3:눈 4:소나기)
    // maxtemp : 최고기온
    // mintemp : 최저기온
    private String date;
    private Map<String, Double> hourTempMap = new TreeMap<>();
    private Map<String, Integer> hourSkyMap = new TreeMap<>();
    private Map<String, Integer> hourPtyMap = new TreeMap<>();
    private Map<String, String> hourWeatherMap = new TreeMap<>();
    private Double minTemp;
    private Double maxTemp;

    public ForecastWeatherDTO(String date) { this.date = date; }

    @Override
    public String toString() {
        return "DayWeather {"
                + "date = '" + date + " | "
                + "hourTempMap = " + hourTempMap + " | "
                + "hourSkyMap = " + hourSkyMap + " | "
                + "hourPtyMap = " + hourPtyMap + " | "
                + "hourWeatherMap = " + hourWeatherMap + " | "
                + "maxTemp = " + maxTemp + " | "
                + "minTemp = " + minTemp
                + "}";
    }
}
