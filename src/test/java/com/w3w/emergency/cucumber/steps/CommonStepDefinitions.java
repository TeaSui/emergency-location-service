package com.w3w.emergency.cucumber.steps;

import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CommonStepDefinitions {

    @Autowired
    private SharedState sharedState;

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int statusCode) throws Exception {
        sharedState.getResultActions()
                .andExpect(status().is(statusCode));
    }

    @Then("the response should contain a three word address {string}")
    public void theResponseShouldContainThreeWordAddress(String expectedAddress) throws Exception {
        sharedState.getResultActions()
                .andExpect(jsonPath("$.['3wa']").value(expectedAddress));
    }

    @Then("the response should contain latitude {double}")
    public void theResponseShouldContainLatitude(Double expectedLat) throws Exception {
        sharedState.getResultActions()
                .andExpect(jsonPath("$.lat").value(expectedLat));
    }

    @Then("the response should contain longitude {double}")
    public void theResponseShouldContainLongitude(Double expectedLng) throws Exception {
        sharedState.getResultActions()
                .andExpect(jsonPath("$.lng").value(expectedLng));
    }

    @Then("the response should contain error message {string}")
    public void theResponseShouldContainErrorMessage(String expectedMessage) throws Exception {
        sharedState.getResultActions()
                .andExpect(jsonPath("$.message").value(expectedMessage));
    }

    @Then("the response should contain suggestions")
    public void theResponseShouldContainSuggestions() throws Exception {
        sharedState.getResultActions()
                .andExpect(jsonPath("$.suggestions").isArray())
                .andExpect(jsonPath("$.suggestions").isNotEmpty());
    }
}
