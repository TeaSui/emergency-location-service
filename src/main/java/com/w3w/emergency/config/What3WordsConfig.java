package com.w3w.emergency.config;

import com.what3words.javawrapper.What3WordsV3;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class What3WordsConfig {

    @Value("${what3words.api.key}")
    private String apiKey;

    @Bean
    public What3WordsV3 what3WordsClient() {
        return new What3WordsV3(apiKey);
    }
}