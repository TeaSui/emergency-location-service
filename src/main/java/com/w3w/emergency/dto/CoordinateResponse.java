package com.w3w.emergency.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CoordinateResponse(
    @JsonProperty("lat") Double latitude,
    @JsonProperty("lng") Double longitude
) {}