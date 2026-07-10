package com.devone.api_lowcost.infrastructure.region;

import com.devone.api_lowcost.domain.port.RegionDetector;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CompositeRegionDetector implements RegionDetector {

    private final List<RegionDetector> detectors;

    public CompositeRegionDetector(List<RegionDetector> detectors) {
        this.detectors = detectors;
    }

    @Override
    public Optional<String> detectRegion(HttpServletRequest request) {
        for (RegionDetector detector : detectors) {
            Optional<String> region = detector.detectRegion(request);
            if (region.isPresent()) {
                return region;
            }
        }
        return Optional.empty();
    }

    @Override
    public String getDetectorName() {
        return "composite";
    }
}
