package com.w3w.emergency.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "geography")
public class GeographyConfig {
    
    private String country;
    private String countryCode;
    private String displayName;
    private Bounds bounds = new Bounds();
    
    @Data
    public static class Bounds {
        private Double north;
        private Double south;
        private Double east;
        private Double west;
    }
    
    public boolean isWithinBounds(Double lat, Double lng) {
        if (lat == null || lng == null) {
            return false;
        }
        
        return lat >= bounds.south && lat <= bounds.north && 
               lng >= bounds.west && lng <= bounds.east;
    }
}