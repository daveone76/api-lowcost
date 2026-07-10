package com.devone.api_lowcost.infrastructure.region;

import com.devone.api_lowcost.domain.port.RegionDetector;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class HeaderRegionDetector implements RegionDetector {

    private static final String REGION_HEADER = "X-Region";

    @Override
    public Optional<String> detectRegion(HttpServletRequest request) {
        String region = request.getHeader(REGION_HEADER);
        if (region != null && !region.isBlank() && region.length() == 2) {
            return Optional.of(region.toUpperCase());
        }
        return Optional.empty();
    }

    @Override
    public String getDetectorName() {
        return "header";
    }
}
