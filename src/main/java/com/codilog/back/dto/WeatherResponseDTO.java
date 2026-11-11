package com.codilog.back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class WeatherResponseDTO {
    private CurrentWeatherDTO currentWeather;
    private Map<String, ForecastWeatherDTO> forecastWeather;
    private Map<String, String> address;
    private CoordiDTO coordi;
    private String coordiMessage;

    public WeatherResponseDTO(CurrentWeatherDTO currentWeather, Map<String, ForecastWeatherDTO> forecastWeather) {
        this.currentWeather = currentWeather;
        this.forecastWeather = forecastWeather;
    }

    public void setAddress(Map<String, String> address) {
        this.address = address;
    }

    public void setCoordiDto(CoordiDTO coordi) {
        this.coordi = coordi;
    }

    public void setCoordiMessage(String coordiMessage) {
        this.coordiMessage = coordiMessage;
    }

}
