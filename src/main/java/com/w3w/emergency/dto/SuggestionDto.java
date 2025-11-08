package com.w3w.emergency.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SuggestionDto(
    @JsonProperty("country") String country,
    @JsonProperty("nearestPlace") String nearestPlace,
    @JsonProperty("words") String words
) {}