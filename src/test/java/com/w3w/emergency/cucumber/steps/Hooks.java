package com.w3w.emergency.cucumber.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class Hooks {

    @Before
    public void setUp() {
        SharedState.clear();
    }

    @After
    public void tearDown() {
        SharedState.clear();
    }
}
