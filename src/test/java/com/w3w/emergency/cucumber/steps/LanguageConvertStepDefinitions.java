package com.w3w.emergency.cucumber.steps;

import com.w3w.emergency.dto.ThreeWordAddressResponse;
import com.w3w.emergency.exception.LocationValidationException;
import com.w3w.emergency.service.LocationService;
import com.what3words.javawrapper.What3WordsV3;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class LanguageConvertStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LocationService locationService;

    @Autowired
    private What3WordsV3 what3WordsV3;

    private ResultActions resultActions;

    @Given("the language conversion will fail for {string} to language {string}")
    public void theLanguageConversionWillFail(String threeWordAddress, String targetLanguage) {
        when(locationService.convertLanguage(threeWordAddress, targetLanguage))
                .thenThrow(new LocationValidationException(
                        "Language conversion failed for: " + threeWordAddress));
    }

    @When("I request to convert three word address {string} to language {string}")
    public void iRequestToConvertThreeWordAddressToLanguage(String threeWordAddress, String targetLanguage) throws Exception {
        // Only set up success mock if not already configured to throw
        try {
            when(locationService.convertLanguage(threeWordAddress, targetLanguage))
                    .thenReturn(new ThreeWordAddressResponse("beiddgar.llew.ras"));
        } catch (Exception e) {
            // Mock already configured
        }
        resultActions = mockMvc.perform(get("/emergencyapi/language-convert")
                .param("3wa", threeWordAddress)
                .param("target_language", targetLanguage));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert three word address {string} language without target language")
    public void iRequestToConvertLanguageWithoutTargetLanguage(String threeWordAddress) throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/language-convert")
                .param("3wa", threeWordAddress));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert language with target language {string} without three word address")
    public void iRequestToConvertLanguageWithoutThreeWordAddress(String targetLanguage) throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/language-convert")
                .param("target_language", targetLanguage));
        SharedState.setResultActions(resultActions);
    }

    @When("I request to convert language without any parameters")
    public void iRequestToConvertLanguageWithoutAnyParameters() throws Exception {
        resultActions = mockMvc.perform(get("/emergencyapi/language-convert"));
        SharedState.setResultActions(resultActions);
    }
}
