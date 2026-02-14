package com.w3w.emergency.cucumber.steps;

import io.cucumber.java.en.Then;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CommonStepDefinitions {

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int statusCode) throws Exception {
        ResultActions resultActions = SharedState.getResultActions();
        resultActions.andExpect(status().is(statusCode));
    }

    @Then("the response should contain a three word address {string}")
    public void theResponseShouldContainThreeWordAddress(String expectedAddress) throws Exception {
        ResultActions resultActions = SharedState.getResultActions();
        resultActions.andExpect(jsonPath("$.['3wa']").value(expectedAddress));
    }

    @Then("the response should contain latitude {double}")
    public void theResponseShouldContainLatitude(Double expectedLat) throws Exception {
        ResultActions resultActions = SharedState.getResultActions();
        resultActions.andExpect(jsonPath("$.lat").value(expectedLat));
    }

    @Then("the response should contain longitude {double}")
    public void theResponseShouldContainLongitude(Double expectedLng) throws Exception {
        ResultActions resultActions = SharedState.getResultActions();
        resultActions.andExpect(jsonPath("$.lng").value(expectedLng));
    }

    @Then("the response should contain error message {string}")
    public void theResponseShouldContainErrorMessage(String expectedMessage) throws Exception {
        ResultActions resultActions = SharedState.getResultActions();
        resultActions.andExpect(jsonPath("$.message").value(expectedMessage));
    }

    @Then("the response should contain suggestions")
    public void theResponseShouldContainSuggestions() throws Exception {
        ResultActions resultActions = SharedState.getResultActions();
        resultActions.andExpect(jsonPath("$.suggestions").isArray());
        resultActions.andExpect(jsonPath("$.suggestions").isNotEmpty());
    }
}
