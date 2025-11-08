package com.w3w.emergency.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ThreeWordAddressResponse(
    @JsonProperty("3wa") String threeWordAddress
) {}