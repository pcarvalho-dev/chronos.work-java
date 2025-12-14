package com.chronoswork.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class LocationService {
    
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/reverse";
    private static final String USER_AGENT = "ChronosWork/1.0";
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public LocationService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    public String getAddressFromCoordinates(Double latitude, Double longitude) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", USER_AGENT);
            headers.set("Accept", "application/json");
            
            String url = String.format("%s?lat=%s&lon=%s&format=json&addressdetails=1",
                    NOMINATIM_URL, latitude, longitude);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, String.class);
            
            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            
            if (jsonNode.has("display_name")) {
                return jsonNode.get("display_name").asText();
            }
            
            return String.format("%s, %s", latitude, longitude);
        } catch (Exception e) {
            System.err.println("Error fetching address from coordinates: " + e.getMessage());
            return String.format("%s, %s", latitude, longitude);
        }
    }
    
    public boolean isValidCoordinates(Double latitude, Double longitude) {
        return latitude >= -90 && latitude <= 90 &&
               longitude >= -180 && longitude <= 180;
    }
}
