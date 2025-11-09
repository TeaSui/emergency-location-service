package com.w3w.emergency.service;

import com.w3w.emergency.dto.CoordinateResponse;
import com.w3w.emergency.dto.ThreeWordAddressResponse;
import com.w3w.emergency.exception.LocationValidationException;
import com.w3w.emergency.service.impl.LocationServiceImpl;
import com.w3w.emergency.config.GeographyConfig;
import com.what3words.javawrapper.What3WordsV3;
import com.what3words.javawrapper.request.Coordinates;
import com.what3words.javawrapper.request.ConvertTo3WARequest;
import com.what3words.javawrapper.request.ConvertToCoordinatesRequest;
import com.what3words.javawrapper.request.AutosuggestRequest;
import com.what3words.javawrapper.response.APIResponse;
import com.what3words.javawrapper.response.Autosuggest;
import com.what3words.javawrapper.response.ConvertTo3WA;
import com.what3words.javawrapper.response.ConvertToCoordinates;
import com.what3words.javawrapper.response.Suggestion;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class LocationServiceImplTest {

    @Mock
    private What3WordsV3 what3WordsV3;

    @Mock
    private GeographyConfig geographyConfig;

    @InjectMocks
    private LocationServiceImpl locationService;

    @Test
    void shouldConvertCoordinatesToThreeWordAddress() {
        // given
        Double lat = 51.508341;
        Double lng = -0.125499;

        ConvertTo3WA mockResponse = mock(ConvertTo3WA.class);
        when(mockResponse.isSuccessful()).thenReturn(true);
        when(mockResponse.getWords()).thenReturn("daring.lion.race");

        // Create mock builder with correct type
        ConvertTo3WARequest.Builder mockBuilder = mock(ConvertTo3WARequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertTo3wa(any(Coordinates.class))).thenReturn(mockBuilder);

        // when
        ThreeWordAddressResponse result = locationService.convertCoordinateTo3WA(lat, lng);

        // then
        assertThat(result).isNotNull();
        assertThat(result.threeWordAddress()).isEqualTo("daring.lion.race");
        verify(what3WordsV3).convertTo3wa(any(Coordinates.class));
        verify(mockBuilder).execute();
        verify(mockResponse).isSuccessful();
        verify(mockResponse).getWords();
    }

    @Test
    void shouldThrowExceptionWhenConversionFails() {
        // given
        Double lat = 51.508341;
        Double lng = -0.125499;

        ConvertTo3WA mockResponse = mock(ConvertTo3WA.class);
        when(mockResponse.isSuccessful()).thenReturn(false);
        
        // Mock the error for logging 
        APIResponse.What3WordsError mockError = mock(APIResponse.What3WordsError.class);
        when(mockError.getMessage()).thenReturn("Test error message");
        when(mockResponse.getError()).thenReturn(mockError);

        // Create mock builder with correct type
        ConvertTo3WARequest.Builder mockBuilder = mock(ConvertTo3WARequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertTo3wa(any(Coordinates.class))).thenReturn(mockBuilder);

        // when & then
        assertThatThrownBy(() -> locationService.convertCoordinateTo3WA(lat, lng))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("Coordinates supplied do not convert to a 3wa");

        verify(what3WordsV3).convertTo3wa(any(Coordinates.class));
        verify(mockBuilder).execute();
        verify(mockResponse).isSuccessful();
    }

    @Test
    void shouldConvert3WAToCoordinatesSuccessfully() {
        // given
        String threeWordAddress = "daring.lion.race";
        
        ConvertToCoordinates mockResponse = mock(ConvertToCoordinates.class);
        when(mockResponse.isSuccessful()).thenReturn(true);
        
        com.what3words.javawrapper.response.Coordinates mockCoordinates = mock(com.what3words.javawrapper.response.Coordinates.class);
        when(mockCoordinates.getLat()).thenReturn(51.508341);
        when(mockCoordinates.getLng()).thenReturn(-0.125499);
        when(mockResponse.getCoordinates()).thenReturn(mockCoordinates);
        
        ConvertToCoordinatesRequest.Builder mockBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(mockBuilder);
        
        // Mock geoportal config for boundary checking (UK coordinates are within bounds)
        when(geographyConfig.isWithinBounds(51.508341, -0.125499)).thenReturn(true);
        
        // when
        CoordinateResponse result = locationService.convert3WAToCoordinate(threeWordAddress);
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.latitude()).isEqualTo(51.508341);
        assertThat(result.longitude()).isEqualTo(-0.125499);
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(mockBuilder).execute();
        verify(mockResponse).isSuccessful();
        verify(mockResponse, times(2)).getCoordinates(); // Called twice for lat and lng
    }
    
    @Test
    void shouldThrowExceptionWhenAPIFailsWithoutSuggestions() {
        // given
        String threeWordAddress = "invalid.word.address";
        
        ConvertToCoordinates mockResponse = mock(ConvertToCoordinates.class);
        when(mockResponse.isSuccessful()).thenReturn(false);
        when(mockResponse.getError()).thenReturn(null); // No error details needed for this test
        
        ConvertToCoordinatesRequest.Builder mockBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(mockBuilder);
        
        // Mock autosuggest to return empty suggestions
        Autosuggest mockAutosuggest = mock(Autosuggest.class);
        when(mockAutosuggest.isSuccessful()).thenReturn(true);
        when(mockAutosuggest.getSuggestions()).thenReturn(null);
        
        AutosuggestRequest.Builder mockAutosuggestBuilder = mock(AutosuggestRequest.Builder.class);
        when(mockAutosuggestBuilder.clipToCountry("GB")).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.nResults(3)).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.execute()).thenReturn(mockAutosuggest);
        when(what3WordsV3.autosuggest(threeWordAddress)).thenReturn(mockAutosuggestBuilder);
        
        // when & then
        assertThatThrownBy(() -> locationService.convert3WAToCoordinate(threeWordAddress))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("3wa address supplied has invalid format");
            
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(what3WordsV3).autosuggest(threeWordAddress);
    }
    
    @Test
    void shouldThrowExceptionWhenCoordinatesOutsideUKWithoutSuggestions() {
        // given
        String threeWordAddress = "some.new.york";
        
        ConvertToCoordinates mockResponse = mock(ConvertToCoordinates.class);
        when(mockResponse.isSuccessful()).thenReturn(true);
        
        // US coordinates (outside UK)
        com.what3words.javawrapper.response.Coordinates mockCoordinates = mock(com.what3words.javawrapper.response.Coordinates.class);
        when(mockCoordinates.getLat()).thenReturn(40.7128);
        when(mockCoordinates.getLng()).thenReturn(-74.0060);
        when(mockResponse.getCoordinates()).thenReturn(mockCoordinates);
        
        ConvertToCoordinatesRequest.Builder mockBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(mockBuilder);
        
        // Mock autosuggest to return empty suggestions
        Autosuggest mockAutosuggest = mock(Autosuggest.class);
        when(mockAutosuggest.isSuccessful()).thenReturn(true);
        when(mockAutosuggest.getSuggestions()).thenReturn(null);
        
        AutosuggestRequest.Builder mockAutosuggestBuilder = mock(AutosuggestRequest.Builder.class);
        when(mockAutosuggestBuilder.clipToCountry("GB")).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.nResults(3)).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.execute()).thenReturn(mockAutosuggest);
        when(what3WordsV3.autosuggest(threeWordAddress)).thenReturn(mockAutosuggestBuilder);
        
        // when & then
        assertThatThrownBy(() -> locationService.convert3WAToCoordinate(threeWordAddress))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("3wa address is outside United Kingdom boundaries");
            
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(what3WordsV3).autosuggest(threeWordAddress);
    }

    @Test
    void shouldThrowExceptionWhenAPIFailsWithSuggestions() {
        // given
        String threeWordAddress = "invalid.word.address";
        
        ConvertToCoordinates mockResponse = mock(ConvertToCoordinates.class);
        when(mockResponse.isSuccessful()).thenReturn(false);
        when(mockResponse.getError()).thenReturn(null);
        
        ConvertToCoordinatesRequest.Builder mockBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(mockBuilder);
        
        // Mock geoportal config for country suggestions
        when(geographyConfig.getDisplayName()).thenReturn("United Kingdom");
        when(geographyConfig.getCountryCode()).thenReturn("GB");
        
        // Mock autosuggest to return country suggestions
        Suggestion mockSuggestion = mock(Suggestion.class);
        when(mockSuggestion.getCountry()).thenReturn("GB");
        when(mockSuggestion.getNearestPlace()).thenReturn("London");
        when(mockSuggestion.getWords()).thenReturn("valid.uk.suggestion");
        
        Autosuggest mockAutosuggest = mock(Autosuggest.class);
        when(mockAutosuggest.isSuccessful()).thenReturn(true);
        when(mockAutosuggest.getSuggestions()).thenReturn(List.of(mockSuggestion));
        
        AutosuggestRequest.Builder mockAutosuggestBuilder = mock(AutosuggestRequest.Builder.class);
        when(mockAutosuggestBuilder.clipToCountry("GB")).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.nResults(3)).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.execute()).thenReturn(mockAutosuggest);
        when(what3WordsV3.autosuggest(threeWordAddress)).thenReturn(mockAutosuggestBuilder);
        
        // when & then
        assertThatThrownBy(() -> locationService.convert3WAToCoordinate(threeWordAddress))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("3wa not recognised: " + threeWordAddress)
            .satisfies(ex -> {
                LocationValidationException exception = (LocationValidationException) ex;
                assertThat(exception.hasSuggestions()).isTrue();
                assertThat(exception.getSuggestions()).hasSize(1);
                assertThat(exception.getSuggestions().get(0).country()).isEqualTo("GB");
                assertThat(exception.getSuggestions().get(0).nearestPlace()).isEqualTo("London");
                assertThat(exception.getSuggestions().get(0).words()).isEqualTo("valid.uk.suggestion");
            });
            
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(what3WordsV3).autosuggest(threeWordAddress);
    }
    
    @Test
    void shouldThrowExceptionWhenCoordinatesOutsideUKWithSuggestions() {
        // given
        String threeWordAddress = "some.new.york";
        
        ConvertToCoordinates mockResponse = mock(ConvertToCoordinates.class);
        when(mockResponse.isSuccessful()).thenReturn(true);
        
        // US coordinates (outside UK)
        com.what3words.javawrapper.response.Coordinates mockCoordinates = mock(com.what3words.javawrapper.response.Coordinates.class);
        when(mockCoordinates.getLat()).thenReturn(40.7128);
        when(mockCoordinates.getLng()).thenReturn(-74.0060);
        when(mockResponse.getCoordinates()).thenReturn(mockCoordinates);
        
        ConvertToCoordinatesRequest.Builder mockBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(mockBuilder.execute()).thenReturn(mockResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(mockBuilder);
        
        // Mock geoportal config for boundary checking (US coordinates are outside bounds)
        when(geographyConfig.isWithinBounds(40.7128, -74.0060)).thenReturn(false);
        when(geographyConfig.getDisplayName()).thenReturn("United Kingdom");
        when(geographyConfig.getCountryCode()).thenReturn("GB");
        
        // Mock autosuggest to return country suggestions
        Suggestion mockSuggestion = mock(Suggestion.class);
        when(mockSuggestion.getCountry()).thenReturn("GB");
        when(mockSuggestion.getNearestPlace()).thenReturn("Manchester");
        when(mockSuggestion.getWords()).thenReturn("another.uk.suggestion");
        
        Autosuggest mockAutosuggest = mock(Autosuggest.class);
        when(mockAutosuggest.isSuccessful()).thenReturn(true);
        when(mockAutosuggest.getSuggestions()).thenReturn(List.of(mockSuggestion));
        
        AutosuggestRequest.Builder mockAutosuggestBuilder = mock(AutosuggestRequest.Builder.class);
        when(mockAutosuggestBuilder.clipToCountry("GB")).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.nResults(3)).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.execute()).thenReturn(mockAutosuggest);
        when(what3WordsV3.autosuggest(threeWordAddress)).thenReturn(mockAutosuggestBuilder);
        
        // when & then
        assertThatThrownBy(() -> locationService.convert3WAToCoordinate(threeWordAddress))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("3wa not recognised: " + threeWordAddress)
            .satisfies(ex -> {
                LocationValidationException exception = (LocationValidationException) ex;
                assertThat(exception.hasSuggestions()).isTrue();
                assertThat(exception.getSuggestions()).hasSize(1);
                assertThat(exception.getSuggestions().get(0).country()).isEqualTo("GB");
                assertThat(exception.getSuggestions().get(0).nearestPlace()).isEqualTo("Manchester");
                assertThat(exception.getSuggestions().get(0).words()).isEqualTo("another.uk.suggestion");
            });
            
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(what3WordsV3).autosuggest(threeWordAddress);
        verify(mockResponse, times(2)).getCoordinates(); // Called twice for lat and lng
    }

    @Test
    void shouldConvertLanguageSuccessfully() {
        // given
        String threeWordAddress = "daring.lion.race";
        String targetLanguage = "cy";
        
        // Step 1: Mock the coordinate conversion for UK bounds validation
        ConvertToCoordinates coordinateResponse = mock(ConvertToCoordinates.class);
        when(coordinateResponse.isSuccessful()).thenReturn(true);
        
        com.what3words.javawrapper.response.Coordinates mockCoordinates = mock(com.what3words.javawrapper.response.Coordinates.class);
        when(mockCoordinates.getLat()).thenReturn(51.508341);
        when(mockCoordinates.getLng()).thenReturn(-0.125499);
        when(coordinateResponse.getCoordinates()).thenReturn(mockCoordinates);
        
        ConvertToCoordinatesRequest.Builder coordinateBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(coordinateBuilder.execute()).thenReturn(coordinateResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(coordinateBuilder);
        
        // Mock geoportal config for boundary checking (coordinates are within bounds)
        when(geographyConfig.isWithinBounds(51.508341, -0.125499)).thenReturn(true);
        
        // Step 2: Mock the language conversion
        ConvertTo3WA languageResponse = mock(ConvertTo3WA.class);
        when(languageResponse.isSuccessful()).thenReturn(true);
        when(languageResponse.getWords()).thenReturn("beiddgar.llew.ras");
        
        ConvertTo3WARequest.Builder languageBuilder = mock(ConvertTo3WARequest.Builder.class);
        when(languageBuilder.language(targetLanguage)).thenReturn(languageBuilder);
        when(languageBuilder.execute()).thenReturn(languageResponse);
        
        // Need to return different builders for different calls
        when(what3WordsV3.convertTo3wa(any(Coordinates.class))).thenReturn(languageBuilder);
        
        // when
        ThreeWordAddressResponse result = locationService.convertLanguage(threeWordAddress, targetLanguage);
        
        // then
        assertThat(result).isNotNull();
        assertThat(result.threeWordAddress()).isEqualTo("beiddgar.llew.ras");
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(what3WordsV3).convertTo3wa(any(Coordinates.class));
        verify(languageBuilder).language(targetLanguage);
        verify(languageBuilder).execute();
        verify(languageResponse).isSuccessful();
        verify(languageResponse).getWords();
    }
    
    @Test
    void shouldThrowExceptionWhenLanguageConversionFails() {
        // given
        String threeWordAddress = "daring.lion.race";
        String targetLanguage = "invalid";
        
        // Step 1: Mock successful coordinate conversion for UK bounds validation
        ConvertToCoordinates coordinateResponse = mock(ConvertToCoordinates.class);
        when(coordinateResponse.isSuccessful()).thenReturn(true);
        
        com.what3words.javawrapper.response.Coordinates mockCoordinates = mock(com.what3words.javawrapper.response.Coordinates.class);
        when(mockCoordinates.getLat()).thenReturn(51.508341);
        when(mockCoordinates.getLng()).thenReturn(-0.125499);
        when(coordinateResponse.getCoordinates()).thenReturn(mockCoordinates);
        
        ConvertToCoordinatesRequest.Builder coordinateBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(coordinateBuilder.execute()).thenReturn(coordinateResponse);
        when(what3WordsV3.convertToCoordinates(threeWordAddress)).thenReturn(coordinateBuilder);
        
        // Mock geoportal config for boundary checking (coordinates are within bounds)
        when(geographyConfig.isWithinBounds(51.508341, -0.125499)).thenReturn(true);
        
        // Step 2: Mock failed language conversion
        ConvertTo3WA languageResponse = mock(ConvertTo3WA.class);
        when(languageResponse.isSuccessful()).thenReturn(false);
        
        APIResponse.What3WordsError mockError = mock(APIResponse.What3WordsError.class);
        when(languageResponse.getError()).thenReturn(mockError);
        
        ConvertTo3WARequest.Builder languageBuilder = mock(ConvertTo3WARequest.Builder.class);
        when(languageBuilder.language(targetLanguage)).thenReturn(languageBuilder);
        when(languageBuilder.execute()).thenReturn(languageResponse);
        when(what3WordsV3.convertTo3wa(any(Coordinates.class))).thenReturn(languageBuilder);
        
        // when & then
        assertThatThrownBy(() -> locationService.convertLanguage(threeWordAddress, targetLanguage))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("Language conversion failed for: " + threeWordAddress);
            
        verify(what3WordsV3).convertToCoordinates(threeWordAddress);
        verify(what3WordsV3).convertTo3wa(any(Coordinates.class));
        verify(languageBuilder).language(targetLanguage);
        verify(languageBuilder).execute();
        verify(languageResponse).isSuccessful();
    }
    
    @Test
    void shouldThrowExceptionWhenInputAddressInvalidForLanguageConversion() {
        // given
        String invalidThreeWordAddress = "invalid.word.address";
        String targetLanguage = "cy";
        
        // Mock coordinate conversion failure (this validates UK bounds first)
        ConvertToCoordinates coordinateResponse = mock(ConvertToCoordinates.class);
        when(coordinateResponse.isSuccessful()).thenReturn(false);
        when(coordinateResponse.getError()).thenReturn(null);
        
        ConvertToCoordinatesRequest.Builder coordinateBuilder = mock(ConvertToCoordinatesRequest.Builder.class);
        when(coordinateBuilder.execute()).thenReturn(coordinateResponse);
        when(what3WordsV3.convertToCoordinates(invalidThreeWordAddress)).thenReturn(coordinateBuilder);
        
        // Mock geoportal config for boundary checking (US coordinates are outside bounds)
        when(geographyConfig.isWithinBounds(40.7128, -74.0060)).thenReturn(false);
        when(geographyConfig.getDisplayName()).thenReturn("United Kingdom");
        when(geographyConfig.getCountryCode()).thenReturn("GB");
        
        // Mock autosuggest to return empty suggestions (no country suggestions)
        Autosuggest mockAutosuggest = mock(Autosuggest.class);
        when(mockAutosuggest.isSuccessful()).thenReturn(true);
        when(mockAutosuggest.getSuggestions()).thenReturn(null);
        
        AutosuggestRequest.Builder mockAutosuggestBuilder = mock(AutosuggestRequest.Builder.class);
        when(mockAutosuggestBuilder.clipToCountry("GB")).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.nResults(3)).thenReturn(mockAutosuggestBuilder);
        when(mockAutosuggestBuilder.execute()).thenReturn(mockAutosuggest);
        when(what3WordsV3.autosuggest(invalidThreeWordAddress)).thenReturn(mockAutosuggestBuilder);
        
        // when & then
        assertThatThrownBy(() -> locationService.convertLanguage(invalidThreeWordAddress, targetLanguage))
            .isInstanceOf(LocationValidationException.class)
            .hasMessage("3wa address supplied has invalid format");
            
        // Verify that we never get to the language conversion step
        verify(what3WordsV3, never()).convertTo3wa(any(Coordinates.class));
        verify(what3WordsV3).convertToCoordinates(invalidThreeWordAddress);
        verify(what3WordsV3).autosuggest(invalidThreeWordAddress);
    }

}