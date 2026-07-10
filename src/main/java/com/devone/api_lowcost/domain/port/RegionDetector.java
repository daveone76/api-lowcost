package com.devone.api_lowcost.domain.port;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

public interface RegionDetector {

    Optional<String> detectRegion(HttpServletRequest request);

    String getDetectorName();
}
