package com.w3w.emergency.validation;

import com.what3words.javawrapper.What3WordsV3;
import com.what3words.javawrapper.response.IsValid3waResponse;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ThreeWordAddressValidator implements ConstraintValidator<ValidThreeWordAddress, String> {

    private static final Logger log = LoggerFactory.getLogger(ThreeWordAddressValidator.class);
    private final What3WordsV3 what3WordsV3;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (StringUtils.isBlank(value)) {
            return false;
        }
        
        try {
            IsValid3waResponse response = what3WordsV3.isValid3wa(value);
            return response.isSuccessful();
        } catch (Exception e) {
            log.error("What3Words API validation failed for '{}': {}", value, e.getMessage());
            throw new RuntimeException("3wa validation service unavailable", e);
        }
    }
}