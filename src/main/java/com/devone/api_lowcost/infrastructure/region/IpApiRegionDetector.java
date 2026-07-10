package com.devone.api_lowcost.infrastructure.region;

import com.devone.api_lowcost.domain.port.RegionDetector;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Component
public class IpApiRegionDetector implements RegionDetector {

    private static final Logger log = LoggerFactory.getLogger(IpApiRegionDetector.class);
    private static final String DEFAULT_REGION = "US";

    private final WebClient webClient;
    private final Duration timeout;

    public IpApiRegionDetector(@Value("${api-lowcost.region.ip-api-timeout:2s}") Duration timeout) {
        this.webClient = WebClient.builder()
                .baseUrl("http://ip-api.com/json")
                .build();
        this.timeout = timeout;
    }

    @Override
    public Optional<String> detectRegion(HttpServletRequest request) {
        String ip = resolveClientIp(request);

        if (ip == null || ip.isBlank() || "127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
            return Optional.of(DEFAULT_REGION);
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.get()
                    .uri("/{ip}", ip)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block(timeout);

            if (response != null && "success".equals(response.get("status"))) {
                String countryCode = (String) response.get("countryCode");
                if (countryCode != null && !countryCode.isBlank()) {
                    return Optional.of(countryCode);
                }
            }
        } catch (Exception e) {
            log.warn("IP-API lookup failed for IP {}: {}", ip, e.getMessage());
        }

        return Optional.of(DEFAULT_REGION);
    }

    @Override
    public String getDetectorName() {
        return "ip-api";
    }

    private String resolveClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
