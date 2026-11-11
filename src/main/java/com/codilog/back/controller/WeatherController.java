package com.codilog.back.controller;

import com.codilog.back.dto.LocationDTO;
import com.codilog.back.dto.WeatherResponseDTO;
import com.codilog.back.service.WeatherCoordiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherCoordiService weatherCoordiService;

    @PostMapping("/weather")
    public WeatherResponseDTO getWeather(@RequestBody LocationDTO location) {
        return weatherCoordiService.getWeatherWithCoordi(location);
    }
}