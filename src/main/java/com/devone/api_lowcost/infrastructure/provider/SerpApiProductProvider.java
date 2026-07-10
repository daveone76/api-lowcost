package com.devone.api_lowcost.infrastructure.provider;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;
import com.devone.api_lowcost.domain.port.ProductProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Component
public class SerpApiProductProvider implements ProductProvider {

    private static final Logger log = LoggerFactory.getLogger(SerpApiProductProvider.class);

    private final WebClient webClient;
    private final String apiKey;
    private final boolean enabled;
    private final Duration timeout;

    public SerpApiProductProvider(
            @Value("${api-lowcost.providers.serpapi.api-key:}") String apiKey,
            @Value("${api-lowcost.providers.serpapi.enabled:false}") boolean enabled,
            @Value("${api-lowcost.providers.serpapi.timeout:5s}") Duration timeout
    ) {
        this.apiKey = apiKey;
        this.enabled = enabled && !apiKey.isBlank();
        this.timeout = timeout;
        this.webClient = WebClient.builder()
                .baseUrl("https://serpapi.com/search")
                .build();
    }

    @Override
    public CompletableFuture<List<ProductOffer>> search(SearchQuery query) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, String> params = new HashMap<>();
                params.put("engine", "google_shopping");
                params.put("q", query.getQuery());
                params.put("api_key", apiKey);
                params.put("gl", query.getRegion());
                params.put("hl", "es");

                @SuppressWarnings("unchecked")
                Map<String, Object> response = webClient.get()
                        .uri(uriBuilder -> {
                            params.forEach(uriBuilder::queryParam);
                            return uriBuilder.build();
                        })
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block(timeout);

                return parseResponse(response);
            } catch (Exception e) {
                log.error("SerpAPI search failed: {}", e.getMessage());
                return List.of();
            }
        });
    }

    @Override
    public String getProviderName() {
        return "serpapi";
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @SuppressWarnings("unchecked")
    private List<ProductOffer> parseResponse(Map<String, Object> response) {
        if (response == null || !response.containsKey("shopping_results")) {
            return List.of();
        }

        List<Map<String, Object>> results = (List<Map<String, Object>>) response.get("shopping_results");
        if (results == null || results.isEmpty()) {
            return List.of();
        }

        List<ProductOffer> offers = new ArrayList<>();
        for (Map<String, Object> item : results) {
            try {
                ProductOffer offer = mapToOffer(item);
                if (offer != null) {
                    offers.add(offer);
                }
            } catch (Exception e) {
                log.warn("Failed to parse SerpAPI result: {}", e.getMessage());
            }
        }
        return offers;
    }

    private ProductOffer mapToOffer(Map<String, Object> item) {
        String title = (String) item.get("title");
        String store = (String) item.get("store");
        String price = (String) item.get("price");
        String link = (String) item.get("link");
        String thumbnail = (String) item.get("thumbnail");

        if (title == null || price == null) {
            return null;
        }

        BigDecimal parsedPrice = parsePrice(price);
        String currency = extractCurrency(price);

        return ProductOffer.builder()
                .productName(title)
                .storeName(store != null ? store : "Unknown")
                .originalPrice(parsedPrice)
                .finalPrice(parsedPrice)
                .currency(currency)
                .shippingCost(BigDecimal.ZERO)
                .available(true)
                .productUrl(link != null ? link : "")
                .couponUrls(List.of())
                .bankPromotions(List.of())
                .dataSource(getProviderName())
                .lastUpdated(Instant.now())
                .thumbnailUrl(thumbnail)
                .build();
    }

    private BigDecimal parsePrice(String price) {
        if (price == null || price.isBlank()) return BigDecimal.ZERO;
        String cleaned = price.replaceAll("[^0-9.,]", "");
        cleaned = cleaned.replace(",", "");
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private String extractCurrency(String price) {
        if (price == null) return "USD";
        if (price.contains("$")) {
            if (price.contains("MX") || price.contains("MXN")) return "MXN";
            if (price.contains("US")) return "USD";
            return "USD";
        }
        if (price.contains("€")) return "EUR";
        if (price.contains("£")) return "GBP";
        return "USD";
    }
}
