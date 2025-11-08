package com.w3w.emergency.controller;

import com.w3w.emergency.dto.CoordinateResponse;
import com.w3w.emergency.dto.ThreeWordAddressResponse;
import com.w3w.emergency.service.LocationService;
import com.w3w.emergency.validation.ValidThreeWordAddress;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/emergencyapi")
@Validated
@RequiredArgsConstructor
@Tag(name = "Emergency Location API", description = "UK-based emergency location services using What3Words")
public class EmergencyLocationController {

    private final LocationService locationService;

    @GetMapping("/coord-to-3wa")
    @Operation(summary = "Convert coordinates to 3WA", description = "Convert lat/lng to three word address")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "400", description = "Invalid coordinates"),
        @ApiResponse(responseCode = "503", description = "Service unavailable")
    })
    public ResponseEntity<ThreeWordAddressResponse> convertCoordinateTo3WA(
            @Parameter(description = "Latitude", required = true, example = "51.508341")
            @RequestParam("lat")
            Double lat,
            
            @Parameter(description = "Longitude", required = true, example = "-0.125499")
            @RequestParam("lng")
            Double lng
    ) {
        return ResponseEntity.ok(locationService.convertCoordinateTo3WA(lat, lng));
    }

    @GetMapping("/3wa-to-coord")
    @Operation(summary = "Convert 3WA to coordinates", description = "Convert three word address to lat/lng")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "400", description = "Invalid 3WA or outside UK"),
        @ApiResponse(responseCode = "503", description = "Service unavailable")
    })
    public ResponseEntity<CoordinateResponse> convert3WAToCoordinate(
            @Parameter(description = "Three word address", required = true, example = "daring.lion.race")
            @RequestParam("3wa")
            @ValidThreeWordAddress
            String threeWordAddress
    ) {
        
        return ResponseEntity.ok(locationService.convert3WAToCoordinate(threeWordAddress));
    }

    @GetMapping("/language-convert")
    @Operation(summary = "Convert 3WA to different language", description = "Convert 3WA to target language")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success"),
        @ApiResponse(responseCode = "400", description = "Invalid 3WA or language code"),
        @ApiResponse(responseCode = "503", description = "Service unavailable")
    })
    public ResponseEntity<ThreeWordAddressResponse> convertLanguage(
            @Parameter(description = "Three word address", required = true, example = "daring.lion.race")
            @RequestParam("3wa")
            @ValidThreeWordAddress
            String threeWordAddress,
            
            @Parameter(description = "Target language code", required = true, example = "cy")
            @RequestParam("target_language")
            @Size(min = 2, max = 3, message = "Language code must be 2-3 characters")
            String targetLanguage
    ) {
        
        return ResponseEntity.ok(locationService.convertLanguage(threeWordAddress, targetLanguage));
    }
}