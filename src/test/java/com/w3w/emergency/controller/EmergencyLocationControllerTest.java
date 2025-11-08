package com.w3w.emergency.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.w3w.emergency.dto.CoordinateResponse;
import com.w3w.emergency.dto.ThreeWordAddressResponse;
import com.w3w.emergency.service.LocationService;
import com.what3words.javawrapper.What3WordsV3;
import com.what3words.javawrapper.response.IsValid3waResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmergencyLocationController.class)
@TestPropertySource(properties = "what3words.api.key=test-key")
class EmergencyLocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LocationService locationService;
    
    @MockBean
    private What3WordsV3 what3WordsV3;

    // API 1: Coordinates to 3WA - Parameter Validation Tests
    @Test
    void shouldConvertCoordinatesTo3WA() throws Exception {
        // given
        when(locationService.convertCoordinateTo3WA(51.508341, -0.125499))
            .thenReturn(new ThreeWordAddressResponse("daring.lion.race"));

        // when & then
        mockMvc.perform(get("/emergencyapi/coord-to-3wa")
                .param("lat", "51.508341")
                .param("lng", "-0.125499"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.['3wa']").value("daring.lion.race"));
    }

    @Test
    void shouldReturn400WhenLatitudeMissing() throws Exception {
        mockMvc.perform(get("/emergencyapi/coord-to-3wa")
                .param("lng", "-0.125499"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenLongitudeMissing() throws Exception {
        mockMvc.perform(get("/emergencyapi/coord-to-3wa")
                .param("lat", "51.508341"))
                .andExpect(status().isBadRequest());
    }

    // API 2: 3WA to Coordinates - Success and Parameter Validation Tests
    @Test
    void shouldConvert3WAToCoordinates() throws Exception {
        // given
        IsValid3waResponse validationResponse = mock(IsValid3waResponse.class);
        when(validationResponse.isSuccessful()).thenReturn(true);
        when(what3WordsV3.isValid3wa("daring.lion.race")).thenReturn(validationResponse);
        
        when(locationService.convert3WAToCoordinate("daring.lion.race"))
            .thenReturn(new CoordinateResponse(51.508341, -0.125499));

        // when & then
        mockMvc.perform(get("/emergencyapi/3wa-to-coord")
                .param("3wa", "daring.lion.race"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lat").value(51.508341))
                .andExpect(jsonPath("$.lng").value(-0.125499));
    }
    
    @Test
    void shouldReturn400WhenThreeWordAddressMissing() throws Exception {
        mockMvc.perform(get("/emergencyapi/3wa-to-coord"))
                .andExpect(status().isBadRequest());
    }

    // API 3: Language Convert - Success and Parameter Validation Tests
    @Test
    void shouldConvertLanguage() throws Exception {
        // given
        IsValid3waResponse validationResponse = mock(IsValid3waResponse.class);
        when(validationResponse.isSuccessful()).thenReturn(true);
        when(what3WordsV3.isValid3wa("daring.lion.race")).thenReturn(validationResponse);
        
        when(locationService.convertLanguage("daring.lion.race", "cy"))
            .thenReturn(new ThreeWordAddressResponse("beiddgar.llew.ras"));

        // when & then
        mockMvc.perform(get("/emergencyapi/language-convert")
                .param("3wa", "daring.lion.race")
                .param("target_language", "cy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.['3wa']").value("beiddgar.llew.ras"));
    }
    
    @Test
    void shouldReturn400WhenTargetLanguageMissing() throws Exception {
        mockMvc.perform(get("/emergencyapi/language-convert")
                .param("3wa", "daring.lion.race"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400When3WAMissingInLanguageConvert() throws Exception {
        mockMvc.perform(get("/emergencyapi/language-convert")
                .param("target_language", "cy"))
                .andExpect(status().isBadRequest());
    }
}