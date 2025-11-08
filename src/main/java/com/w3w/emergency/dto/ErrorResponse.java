package com.w3w.emergency.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ErrorResponse {
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("suggestions")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<SuggestionDto> suggestions;

    public ErrorResponse(String message) {
        this.message = message;
    }

    public ErrorResponse(String message, List<SuggestionDto> suggestions) {
        this.message = message;
        this.suggestions = suggestions;
    }

}