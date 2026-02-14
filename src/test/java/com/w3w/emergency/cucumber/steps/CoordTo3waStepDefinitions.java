package com.w3w.emergency.cucumber.steps;

import com.w3w.emergency.dto.ThreeWordAddressResponse;
import com.w3w.emergency.exception.LocationValidationException;
import com.w3w.emergency.service.LocationService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class CoordTo3waStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LocationService locationService;

    private ResultActions resultActions;

    @Given("the What3Words API is available")
    public void theWhat3WordsAPIIsAvailable() {
        // API is mocked and available by default
    }

    @Given("the What3Words API conversion will fail")
    public void theWhat3WordsAPIConversionWillFail() {
        when(locationService.convertCoordinateTo3WA(anyDouble(), anyDouble()))
                .thenThrow(new LocationValidationException("Coordinates supplied do not convert to a 3wa"));
    }

    @When("I request to convert latitude {double} and longitude {double} to a three word address")
    public void iRequestToConvertCoordinatesToThreeWordAddress(Double lat, Double lng) throws Exception {
        when(locationService.convertCoordinateTo3WA(lat, lng))
                .thenReturn(new ThreeWordAddressResponse("daring.lion.race"));
        resultActions = mockMvc.perform(get("/emergencyapi/coord-to-3wa")
                .param("lat", String.valueOf(lat))
                .param("lng", String.valueOf(lng)));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert coordinates without latitude with longitude {double}")
    public void iRequestToConvertCoordinatesWithoutLatitude(Double lng) throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/coord-to-3wa")
                .param("lng", String.valueOf(lng)));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert coordinates with latitude {double} without longitude")
    public void iRequestToConvertCoordinatesWithoutLongitude(Double lat) throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/coord-to-3wa")
                .param("lat", String.valueOf(lat)));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert coordinates without any parameters")
    public void iRequestToConvertCoordinatesWithoutAnyParameters() throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/coord-to-3wa"));
        SharedState.setResultActions(resultActions);
    }
}
