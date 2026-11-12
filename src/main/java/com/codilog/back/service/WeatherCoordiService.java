package com.codilog.back.service;

import com.codilog.back.dto.CoordiDTO;
import com.codilog.back.dto.LocationDTO;
import com.codilog.back.dto.WeatherResponseDTO;
import com.codilog.back.exception.CustomException;
import com.codilog.back.exception.GeminiQuotaExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class WeatherCoordiService {
    private final WeatherService weatherService;
    private final RecommendService recommendService;
    private final ObjectMapper objectMapper;

    // 날씨 및 추천코디
    public WeatherResponseDTO getWeatherWithCoordi(LocationDTO location) {
        WeatherResponseDTO weatherResponseDto = weatherService.WeatherWithLocationData(location.getLat(), location.getLon());

        try {

            boolean testQuotaError = true;

            if(testQuotaError) {
                throw new GeminiQuotaExceededException();
            }

            String raw = recommendService.getCoordi(weatherResponseDto);

            CoordiDTO coordi = parseCoordi(raw);

            weatherResponseDto.setCoordiDto(coordi);
        } catch (GeminiQuotaExceededException e) {
            weatherResponseDto.setCoordiMessage("AI  사용량을 초과했습니다.\n내일 다시 이용해 주세요.");
        } catch (Exception e) {
            throw new CustomException("날씨 정보를 불러오는데 실패하였습니다.");
        }


        return weatherResponseDto;
    }

    public CoordiDTO parseCoordi(String raw) {
        try {
            String cleaned = raw.replace("```json", "")
                    .replace("```", "")
                    .trim();

            int start = cleaned.indexOf("{");
            int end = cleaned.indexOf("}");

            if(start == -1 || end == -1 || start > end) {
                throw new RuntimeException("JSON not found");
            }

            String json = cleaned.substring(start, end+1);

            return objectMapper.readValue(json, CoordiDTO.class);
        } catch(Exception e) {
            return new CoordiDTO("", "", "");
        }
    }

}
