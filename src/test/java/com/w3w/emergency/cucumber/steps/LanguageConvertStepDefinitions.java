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

    @Autowired
    private SharedState sharedState;

    @Given("the language conversion for {string} to {string} will fail")
    public void theLanguageConversionWillFail(String threeWordAddress, String targetLanguage) {
        when(locationService.convertLanguage(threeWordAddress, targetLanguage))
                .thenThrow(new LocationValidationException(
                        "Language conversion failed for: " + threeWordAddress));
    }

    @When("I request to convert {string} to language {string}")
    public void iRequestToConvertToLanguage(String threeWordAddress, String targetLanguage) throws Exception {
        // Set up success mock only if not already stubbed to throw
        try {
            locationService.convertLanguage(threeWordAddress, targetLanguage);
            // If no exception, set up the success mock
            when(locationService.convertLanguage(threeWordAddress, targetLanguage))
                    .thenReturn(new ThreeWordAddressResponse("beiddgar.llew.ras"));
        } catch (LocationValidationException e) {
            // Already stubbed to throw, leave it
        }

        ResultActions result = mockMvc.perform(get("/emergencyapi/language-convert")
                .param("3wa", threeWordAddress)
                .param("target_language", targetLanguage));
        sharedState.setResultActions(result);
    }

    @When("I request to convert {string} without target language")
    public void iRequestToConvertWithoutTargetLanguage(String threeWordAddress) throws Exception {
        ResultActions result = mockMvc.perform(get("/emergencyapi/language-convert")
                .param("3wa", threeWordAddress));
        sharedState.setResultActions(result);
    }

    @When("I request language conversion without three word address with language {string}")
    public void iRequestLanguageConversionWithoutThreeWordAddress(String targetLanguage) throws Exception {
        ResultActions result = mockMvc.perform(get("/emergencyapi/language-convert")
                .param("target_language", targetLanguage));
        sharedState.setResultActions(result);
    }

    @When("I request language conversion without any parameters")
    public void iRequestLanguageConversionWithoutAnyParameters() throws Exception {
        ResultActions result = mockMvc.perform(get("/emergencyapi/language-convert"));
        sharedState.setResultActions(result);
    }
}
