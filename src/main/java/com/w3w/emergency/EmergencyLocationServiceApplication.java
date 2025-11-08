package com.w3w.emergency;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class EmergencyLocationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmergencyLocationServiceApplication.class, args);
    }

}
