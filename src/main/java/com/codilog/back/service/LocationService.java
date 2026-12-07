package com.codilog.back.service;


import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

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

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try{
            String body = response.getBody();

            if(body == null || !body.stripLeading(). startsWith("{")) {
                throw new RuntimeException("Nominatim에서 JSON이 아닌 응답을 반환했습니다.");
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());

            JsonNode address = root.path("address");

            String city = address.path("city").asText("");
            String district = address.path("borough").asText("");

            Map<String, String> addressMap = new HashMap<>();

            addressMap.put("city", city);
            addressMap.put("district", district);


            return addressMap;

        } catch(Exception e) {
            throw new RuntimeException("주소 변환 실패", e);
        }
    }
}