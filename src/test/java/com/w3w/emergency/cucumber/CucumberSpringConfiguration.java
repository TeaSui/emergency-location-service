package com.w3w.emergency.cucumber;

import com.w3w.emergency.controller.EmergencyLocationController;
import com.w3w.emergency.service.LocationService;
import com.what3words.javawrapper.What3WordsV3;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.test.context.TestPropertySource;

@CucumberContextConfiguration
@WebMvcTest(EmergencyLocationController.class)
@TestPropertySource(properties = "what3words.api.key=test-key")
public class CucumberSpringConfiguration {

    @MockBean
    private LocationService locationService;

    @MockBean
    private What3WordsV3 what3WordsV3;
}
