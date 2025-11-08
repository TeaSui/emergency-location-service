package com.w3w.emergency.exception;

import com.w3w.emergency.dto.SuggestionDto;

import java.util.List;
import java.util.Objects;

public class LocationValidationException extends RuntimeException {
    
    private List<SuggestionDto> suggestions = List.of();

    public LocationValidationException(String message) {
        super(message);
    }

    public LocationValidationException(String message, List<SuggestionDto> suggestions) {
        super(message);
        this.suggestions = suggestions;
    }

    public LocationValidationException(String message, Throwable cause) {
        super(message, cause);
    }

    public List<SuggestionDto> getSuggestions() {
        return suggestions;
    }

    public boolean hasSuggestions() {
        return Objects.nonNull(suggestions) && !suggestions.isEmpty();
    }
}