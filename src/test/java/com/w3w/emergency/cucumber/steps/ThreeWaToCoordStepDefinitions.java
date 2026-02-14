package com.w3w.emergency.cucumber.steps;

import com.w3w.emergency.dto.CoordinateResponse;
import com.w3w.emergency.dto.SuggestionDto;
import com.w3w.emergency.exception.LocationValidationException;
import com.w3w.emergency.service.LocationService;
import com.what3words.javawrapper.What3WordsV3;
import com.what3words.javawrapper.response.IsValid3waResponse;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class ThreeWaToCoordStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LocationService locationService;

    @Autowired
    private What3WordsV3 what3WordsV3;

    private ResultActions resultActions;

    @Given("the three word address {string} is valid")
    public void theThreeWordAddressIsValid(String threeWordAddress) {
        IsValid3waResponse validationResponse = mock(IsValid3waResponse.class);
        when(validationResponse.isSuccessful()).thenReturn(true);
        when(what3WordsV3.isValid3wa(threeWordAddress)).thenReturn(validationResponse);
    }

    @Given("the What3Words API coordinate conversion will fail for {string}")
    public void theWhat3WordsAPICoordinateConversionWillFail(String threeWordAddress) {
        when(locationService.convert3WAToCoordinate(threeWordAddress))
                .thenThrow(new LocationValidationException("3wa address supplied has invalid format"));
    }

    @Given("the What3Words API coordinate conversion will fail for {string} with suggestions")
    public void theWhat3WordsAPICoordinateConversionWillFailWithSuggestions(String threeWordAddress) {
        List<SuggestionDto> suggestions = List.of(
                new SuggestionDto("GB", "London", "valid.uk.suggestion")
        );
        when(locationService.convert3WAToCoordinate(threeWordAddress))
                .thenThrow(new LocationValidationException(
                        "3wa not recognised: " + threeWordAddress, suggestions));
    }

    @Given("the three word address {string} resolves to coordinates outside UK")
    public void theThreeWordAddressResolvesToCoordinatesOutsideUK(String threeWordAddress) {
        when(locationService.convert3WAToCoordinate(threeWordAddress))
                .thenThrow(new LocationValidationException(
                        "3wa address is outside United Kingdom boundaries"));
    }

    @When("I request to convert three word address {string} to coordinates")
    public void iRequestToConvertThreeWordAddressToCoordinates(String threeWordAddress) throws Exception {
        // Only set up success mock if not already set up with an exception
        try {
            when(locationService.convert3WAToCoordinate(threeWordAddress))
                    .thenReturn(new CoordinateResponse(51.508341, -0.125499));
        } catch (Exception e) {
            // Mock already configured to throw, which is fine
        }
        resultActions = mockMvc.perform(get("/emergencyapi/3wa-to-coord")
                .param("3wa", threeWordAddress));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert three word address without providing the parameter")
    public void iRequestToConvertThreeWordAddressWithoutParameter() throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/3wa-to-coord"));
        SharedState.setResultActions(resultActions);
    }
}
