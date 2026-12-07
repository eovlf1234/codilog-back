
package com.codilog.back.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class LocationService {

    public Map<String, String> getAddress(double lat, double lon) {
        String url = "https://nominatim.openstreetmap.org/reverse"
                + "?lat=" + lat
                + "&lon=" + lon
                + "&format=json";

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "Codilog/1.0 (https://codilog-front.pages.dev)");
        headers.set("Accept-Language", "ko");
        headers.set("Accept", "application/json");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            String body = response.getBody();

            // HTTP 응답 정보 확인
            log.info("========== Nominatim 응답 ==========");
            log.info("HTTP Status: {}", response.getStatusCode());
            log.info("Content-Type: {}", response.getHeaders().getContentType());
            log.info("Body Length: {}", body == null ? 0 : body.length());
            log.info("Body Preview: {}", getPreview(body));
            log.info("====================================");

            // JSON 응답 확인
            if (body == null || !body.stripLeading().startsWith("{")) {
                throw new RuntimeException(
                        "JSON이 아닌 응답입니다. Content-Type: "
                                + response.getHeaders().getContentType()
                );
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(body);

            JsonNode address = root.path("address");

            String city = address.path("city").asText("");
            String district = address.path("borough").asText("");

            Map<String, String> addressMap = new HashMap<>();
            addressMap.put("city", city);
            addressMap.put("district", district);

            return addressMap;

        } catch (HttpStatusCodeException e) {

            // HTTP 4xx, 5xx 오류
            log.error("Nominatim HTTP 오류");
            log.error("Status: {}", e.getStatusCode());
            log.error("Response Headers: {}", e.getResponseHeaders());
            log.error("Response Body: {}", getPreview(e.getResponseBodyAsString()), e);

            throw new RuntimeException("Nominatim HTTP 오류", e);

        } catch (ResourceAccessException e) {

            // 연결 실패, 타임아웃 등
            log.error("Nominatim 연결 오류: {}", e.getMessage(), e);

            throw new RuntimeException("Nominatim 연결 실패", e);

        } catch (Exception e) {

            // JSON 파싱 등 기타 오류
            log.error("Nominatim 응답 처리 오류: {}", e.getMessage(), e);

            throw new RuntimeException("주소 변환 실패", e);
        }
    }

    // 응답 본문 최대 500자만 로그 출력
    private String getPreview(String body) {
        if (body == null) {
            return "null";
        }

        String preview = body.replaceAll("[\\r\\n\\t]+", " ");

        return preview.substring(0, Math.min(preview.length(), 500));
    }
}
