package com.w3w.emergency.service.impl;

import com.w3w.emergency.dto.*;
import com.w3w.emergency.exception.LocationValidationException;
import com.w3w.emergency.service.LocationService;
import com.w3w.emergency.config.GeographyConfig;
import com.what3words.javawrapper.What3WordsV3;
import com.what3words.javawrapper.request.Coordinates;
import com.what3words.javawrapper.response.Autosuggest;
import com.what3words.javawrapper.response.ConvertTo3WA;
import com.what3words.javawrapper.response.ConvertToCoordinates;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationServiceImpl.class);

    private final What3WordsV3 what3WordsV3;
    private final GeographyConfig geographyConfig;

    @Override
    @Cacheable(value = "coordinates", key = "#latitude + '_' + #longitude")
    @Retryable(
        value = {java.net.SocketTimeoutException.class, java.io.IOException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000)
    )
    public ThreeWordAddressResponse convertCoordinateTo3WA(Double latitude, Double longitude) {
        log.info("Converting coordinates to 3WA: lat={}, lng={}", latitude, longitude);
        
        // Call What3Words API
        Coordinates coordinates = new Coordinates(latitude, longitude);
        ConvertTo3WA response = what3WordsV3.convertTo3wa(coordinates).execute();
        
        if (response.isSuccessful()) {
            String words = response.getWords();
            log.info("Successfully converted coordinates to 3WA: {},{} -> {}", latitude, longitude, words);
            return new ThreeWordAddressResponse(words);
        } else {
            log.warn("Failed to convert coordinates to 3WA: lat={}, lng={}, error={}, message={}",
                latitude, longitude, response.getError(), response.getError().getMessage());
            throw new LocationValidationException("Coordinates supplied do not convert to a 3wa");
        }
    }

    @Override
    @Cacheable(value = "addresses", key = "#threeWordAddress")
    @Retryable(
        value = {java.net.SocketTimeoutException.class, java.io.IOException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000)
    )
    public CoordinateResponse convert3WAToCoordinate(String threeWordAddress) {
        log.info("Converting 3WA to coordinates: {}", threeWordAddress);

        // Step 1: Call What3Words API
        ConvertToCoordinates response = what3WordsV3.convertToCoordinates(threeWordAddress).execute();
        
        // Step 2: Handle API failure with suggestions
        if (!response.isSuccessful()) {
            log.warn("3WA not recognised by What3Words API: {}, error={}", threeWordAddress, response.getError());
            List<SuggestionDto> suggestions = getCountrySuggestions(threeWordAddress);
            if (!suggestions.isEmpty()) {
                log.info("Found {} {} suggestions for unrecognised 3WA: {}", suggestions.size(), geographyConfig.getDisplayName(), threeWordAddress);
                throw new LocationValidationException("3wa not recognised: " + threeWordAddress, suggestions);
            } else {
                log.warn("No {} suggestions found for unrecognised 3WA: {}", geographyConfig.getDisplayName(), threeWordAddress);
                throw new LocationValidationException("3wa address supplied has invalid format");
            }
        }

        // Step 3: Check configured country boundaries
        Double lat = response.getCoordinates().getLat();
        Double lng = response.getCoordinates().getLng();
        
        if (!geographyConfig.isWithinBounds(lat, lng)) {
            log.warn("3WA coordinates outside {} bounds: {} -> {},{}", geographyConfig.getDisplayName(), threeWordAddress, lat, lng);
            List<SuggestionDto> suggestions = getCountrySuggestions(threeWordAddress);
            if (!suggestions.isEmpty()) {
                log.info("Found {} {} suggestions for out-of-bounds 3WA: {}", suggestions.size(), geographyConfig.getDisplayName(), threeWordAddress);
                throw new LocationValidationException("3wa not recognised: " + threeWordAddress, suggestions);
            } else {
                log.warn("No {} suggestions found for out-of-bounds 3WA: {}", geographyConfig.getDisplayName(), threeWordAddress);
                throw new LocationValidationException("3wa address is outside " + geographyConfig.getDisplayName() + " boundaries");
            }
        }

        log.info("Successfully converted 3WA to coordinates: {} -> {},{}", threeWordAddress, lat, lng);
        return new CoordinateResponse(lat, lng);
    }

    @Override
    @Cacheable(value = "languages", key = "#threeWordAddress + '_' + #targetLanguage")
    @Retryable(
        value = {java.net.SocketTimeoutException.class, java.io.IOException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000)
    )
    public ThreeWordAddressResponse convertLanguage(String threeWordAddress, String targetLanguage) {
        log.info("Converting 3WA language: {} to {}", threeWordAddress, targetLanguage);
        
        // Step 1: Validate UK bounds via coordinate conversion
        CoordinateResponse coordinates = convert3WAToCoordinate(threeWordAddress);
        
        // Step 2: Convert to target language
        Coordinates coords = new Coordinates(coordinates.latitude(), coordinates.longitude());
        ConvertTo3WA response = what3WordsV3.convertTo3wa(coords)
            .language(targetLanguage)
            .execute();
        
        if (!response.isSuccessful()) {
            log.warn("Language conversion failed: {} to {}, error={}", 
                threeWordAddress, targetLanguage, response.getError());
            throw new LocationValidationException("Language conversion failed for: " + threeWordAddress);
        }
        
        String convertedWords = response.getWords();
        log.info("Successfully converted 3WA language: {} -> {} ({})", 
            threeWordAddress, convertedWords, targetLanguage);
        return new ThreeWordAddressResponse(convertedWords);
    }


    private List<SuggestionDto> getCountrySuggestions(String input) {
        log.info("Getting {} suggestions for: {}", geographyConfig.getDisplayName(), input);
        
        try {
            Autosuggest response = what3WordsV3.autosuggest(input)
                .clipToCountry(geographyConfig.getCountryCode())
                .nResults(3)
                .execute();
            
            if (response.isSuccessful() && Objects.nonNull(response.getSuggestions())) {
                List<SuggestionDto> suggestions = new ArrayList<>();
                
                response.getSuggestions().forEach(suggestion -> {
                    suggestions.add(new SuggestionDto(
                        suggestion.getCountry(),
                        suggestion.getNearestPlace(),
                        suggestion.getWords()
                    ));
                });
                
                log.info("Found {} {} suggestions for input: {}", suggestions.size(), geographyConfig.getDisplayName(), input);
                return suggestions;
            } else {
                log.warn("Autosuggest API call unsuccessful for input: {}, error={}", input, response.getError());
            }
        } catch (Exception e) {
            log.error("Failed to get {} suggestions for '{}': {}", geographyConfig.getDisplayName(), input, e.getMessage());
            throw new LocationValidationException("Unable to provide location suggestions due to service unavailability", e);
        }
        
        return new ArrayList<>();
    }

}