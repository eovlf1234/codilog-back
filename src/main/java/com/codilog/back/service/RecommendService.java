package com.codilog.back.service;

import com.codilog.back.dto.WeatherResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
@RequiredArgsConstructor
public class RecommendService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String PROMPT_TEMPLATE = """
            현재 날씨는 %s이고,
            현재 온도는 %.1f도, 최고 %.1f도 최저 %.1f도야.
            오늘의 코디를 한국어로 추천해줘.
            
            반드시 JSON 형식으로 응답해줘
            {
                "top": "",
                "bottom": "",
                "shoes" : ""
            }
            이런식으로 반드시 JSON만 출력하고 다른 부가설명(JSON형식 같은거)은 하지말아줘.
            """;

    // 추천코디
    @Cacheable(value = "coordi", key = "#weatherResponseDto.currentWeather.weather + '_' + #weatherResponseDto.currentWeather.temp")
    public String getCoordi(WeatherResponseDTO weatherResponseDto) {

        // 날씨,온도,최저,최고
        String weather = weatherResponseDto.getCurrentWeather().getWeather();
        double temp = weatherResponseDto.getCurrentWeather().getTemp();
        double maxTemp = weatherResponseDto.getCurrentWeather().getMaxTemp();
        double minTemp = weatherResponseDto.getCurrentWeather().getMinTemp();

        String prompt = PROMPT_TEMPLATE.formatted(weather, temp, maxTemp, minTemp);

        return callGemini(prompt);
//        return """
//                {
//                    "top" : "맨투맨",
//                    "bottom" : "청바지",
//                    "shoes" : "스니커즈"
//                }
//                """;
    }

    // 제미나이
    public String callGemini(String prompt) {
        Client client = new Client.Builder()
                .apiKey(apiKey)
                .build();

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        prompt,
                        null
                );

        return response.text();
    }
}