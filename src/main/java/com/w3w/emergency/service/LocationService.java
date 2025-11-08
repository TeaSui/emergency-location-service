package com.w3w.emergency.service;

import com.w3w.emergency.dto.CoordinateResponse;
import com.w3w.emergency.dto.ThreeWordAddressResponse;

public interface LocationService {
    
    ThreeWordAddressResponse convertCoordinateTo3WA(Double latitude, Double longitude);
    
    CoordinateResponse convert3WAToCoordinate(String threeWordAddress);
    
    ThreeWordAddressResponse convertLanguage(String threeWordAddress, String targetLanguage);
}