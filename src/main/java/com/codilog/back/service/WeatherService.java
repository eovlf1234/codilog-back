package com.codilog.back.service;

import com.codilog.back.dto.CurrentWeatherDTO;
import com.codilog.back.dto.ForecastWeatherDTO;
import com.codilog.back.dto.WeatherResponseDTO;
import com.codilog.back.util.GridConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final LocationService locationService;
    private final @Qualifier("weatherExecutor") Executor weatherExecutor;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kma.api.key}")
    private String apiKey;

    public WeatherResponseDTO WeatherWithLocationData(double lat, double lon) {
        Map<String, String> address = locationService.getAddress(lat, lon);
        WeatherResponseDTO weather = WeatherData(lat, lon);
        weather.setAddress(address);

        return weather;
    }

    public WeatherResponseDTO WeatherData(double lat, double lon) {
        LocalDateTime now = LocalDateTime.now();
        int[] grid = GridConverter.convert(lat, lon);

        // 비동기 처리
        // 오늘날씨
        CompletableFuture<CurrentWeatherDTO> currentFuture =
                CompletableFuture.supplyAsync(() -> getCurrentWeather(grid, now), weatherExecutor);
        // 단기날씨
        CompletableFuture<Map<String, ForecastWeatherDTO>> forecastFuture =
                CompletableFuture.supplyAsync(() -> getForecastWeather(grid, now), weatherExecutor);
        // 최고최저 기온
        CompletableFuture<Map<String, ForecastWeatherDTO>> tempMinFuture =
                CompletableFuture.supplyAsync(() -> getForecastTemp(grid, now, "0200"), weatherExecutor);

        CompletableFuture.allOf(currentFuture, forecastFuture, tempMinFuture).join();

        CurrentWeatherDTO currentWeather = currentFuture.join();
        Map<String, ForecastWeatherDTO> forecastWeather = forecastFuture.join();
        Map<String, ForecastWeatherDTO> temp = tempMinFuture.join();

        // 오늘 날짜
        String today = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        // 최저 최고 기온 셋팅
        ForecastWeatherDTO tempData = temp.get(today);

        if(tempData != null) {
            if(tempData.getMinTemp() != null){
                currentWeather.setMinTemp(tempData.getMinTemp());
            } else {
                currentWeather.setMinTemp(null);
            }
            if(tempData.getMaxTemp() != null) {
                currentWeather.setMaxTemp(tempData.getMaxTemp());
            } else {
                currentWeather.setMaxTemp(null);
            }
        }

        // weather 데이터 설정
        int currentPty = currentWeather.getPty();

        ForecastWeatherDTO skyData =
                forecastWeather.get(now.format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        int sky = skyData != null
                ? skyData.getHourSkyMap().getOrDefault(String.format("%02d00", now.getHour()), 1)
                : 1;

        currentWeather.setWeather(getWeather(currentPty, sky));

        for (ForecastWeatherDTO day : forecastWeather.values()) {
            for (String time : day.getHourTempMap().keySet()) {

                int forecastPty = day.getHourPtyMap().getOrDefault(time, 0);
                int forecastSky = day.getHourSkyMap().getOrDefault(time, 1);

                String weather = getWeather(forecastPty, forecastSky);

                day.getHourWeatherMap().put(time, weather);
            }
        }

        return new WeatherResponseDTO(currentWeather, forecastWeather);
    }

    // 현재 날씨 데이터(초단기실황)
    public CurrentWeatherDTO getCurrentWeather(int[] grid, LocalDateTime now) {
        // 현재 날짜 및 시간
        LocalDateTime baseDateTime = now.minusMinutes(40);

        String baseDate = baseDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String baseTime = String.format("%02d00", baseDateTime.getHour());

        // 현재 온도,습도,강수형태,강수량(초단기실황)
        String url = "https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getUltraSrtNcst"
                + "?serviceKey=" + apiKey
                + "&numOfRows=1000"
                + "&pageNo=1"
                + "&base_date=" + baseDate
                + "&base_time=" + baseTime
                + "&nx=" + grid[0]
                + "&ny=" + grid[1]
                + "&dataType=JSON";

        String result = restTemplate.getForObject(URI.create(url), String.class);   // url > uri로 변경해서 전송

        JsonNode root = objectMapper.readTree(result);

        JsonNode items = root.path("response")
                .path("body")
                .path("items")
                .path("item");

        Map<String, String> weatherMap = new HashMap<>();

        for(JsonNode item : items) {
            String category = item.path("category").asText();
            String value = item.path("obsrValue").asText();
            weatherMap.put(category, value);
        }

        double temp = Double.parseDouble(weatherMap.get("T1H")); // 온도
        int reh = Integer.parseInt(weatherMap.get("REH")); // 습도
        int pty = Integer.parseInt(weatherMap.get("PTY")); // 강수형태
        double rn1 = Double.parseDouble(weatherMap.get("RN1")); // 1시간 강수량

        return new CurrentWeatherDTO(temp, reh, pty, rn1);
    }

    // 단기 날씨
    public Map<String, ForecastWeatherDTO> getForecastWeather(int[] grid, LocalDateTime now) {
        LocalDateTime baseDateTime = getBaseDateTime(now);
        String baseDate = baseDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String baseTime = baseDateTime.format(DateTimeFormatter.ofPattern("HHmm"));

        return callForecastApi(grid, baseDate, baseTime);
    }

    // 온도
    public Map<String, ForecastWeatherDTO> getForecastTemp(int[] grid, LocalDateTime now, String baseTime) {
        String baseDate = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return callForecastApi(grid, baseDate, baseTime);
    }

    // 단기 날씨 데이터
    public Map<String, ForecastWeatherDTO> callForecastApi(int[] grid, String baseDate, String baseTime) {
        // 현재 온도,습도,강수형태,강수량(초단기실황)
        String url = "http://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getVilageFcst"
                + "?serviceKey=" + apiKey
                + "&numOfRows=1000"
                + "&pageNo=1"
                + "&base_date=" + baseDate
                + "&base_time=" + baseTime
                + "&nx=" + grid[0]
                + "&ny=" + grid[1]
                + "&dataType=JSON";

        String result = restTemplate.getForObject(URI.create(url), String.class);

        JsonNode root = objectMapper.readTree(result);

        JsonNode items = root.path("response")
                .path("body")
                .path("items")
                .path("item");

        Map<String, ForecastWeatherDTO> dailyWeather = new TreeMap<>();

        for(JsonNode item : items) {
            String date = item.path("fcstDate").asText();
            String time = item.path("fcstTime").asText().substring(0, 2);
            String category = item.path("category").asText();
            String value = item.path("fcstValue").asText();

            dailyWeather.putIfAbsent(date, new ForecastWeatherDTO(date));
            ForecastWeatherDTO day = dailyWeather.get(date);

            switch(category) {
                case "TMP":
                    day.getHourTempMap().put(time, Double.parseDouble(value));
                    break;
                case "SKY":
                    day.getHourSkyMap().put(time, Integer.parseInt(value));
                    break;
                case "PTY":
                    day.getHourPtyMap().put(time, Integer.parseInt(value));
                    break;
                case "TMX":
                    day.setMaxTemp(Double.parseDouble(value));
                    break;
                case "TMN":
                    day.setMinTemp(Double.parseDouble(value));
                    break;
            }
        }

        return dailyWeather;
    }

    // 단기예보 시간 변경
    private LocalDateTime getBaseDateTime(LocalDateTime now) {
        int hour = now.getHour();

        if(hour < 2) {
            return now.minusDays(1).withHour(23).withMinute(0);
        } else if (hour < 5) {
            return now.withHour(2).withMinute(0);
        } else if (hour < 8) {
            return now.withHour(5).withMinute(0);
        } else if (hour < 11) {
            return now.withHour(8).withMinute(0);
        } else if (hour < 14) {
            return now.withHour(11).withMinute(0);
        } else if (hour < 17) {
            return now.withHour(14).withMinute(0);
        } else if (hour < 20) {
            return now.withHour(17).withMinute(0);
        } else if (hour < 23) {
            return now.withHour(20).withMinute(0);
        } else {
            return now.withHour(23).withMinute(0);
        }
    }

    // pty 값에 따른 weather값 설정
    private String getWeather(int pty, int sky) {
        String weather = "맑음";
        if(pty != 0) {
            weather = switch (pty) {
                case 1 -> "비️";
                case 2 -> "비️/눈️";
                case 3 -> "눈";
                case 4 -> "소나기";
                default -> weather;
            };
        } else {
            weather = switch (sky) {
                case 3 -> "구름많음";
                case 4 -> "흐림";
                default -> weather;
            };
        }
        return weather;
    }
}