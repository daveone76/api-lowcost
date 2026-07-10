package com.devone.api_lowcost.domain.service;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;
import com.devone.api_lowcost.domain.port.ProductProvider;
import com.devone.api_lowcost.domain.port.ScoringStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class ProductSearchService {

    private static final Logger log = LoggerFactory.getLogger(ProductSearchService.class);
    private static final int MAX_RESULTS = 4;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final List<ProductProvider> providers;
    private final ScoringStrategy scoringStrategy;

    public ProductSearchService(List<ProductProvider> providers, ScoringStrategy scoringStrategy) {
        this.providers = providers;
        this.scoringStrategy = scoringStrategy;
    }

    public List<ProductOffer> search(SearchQuery query) {
        List<ProductProvider> activeProviders = providers.stream()
                .filter(ProductProvider::isEnabled)
                .toList();

        if (activeProviders.isEmpty()) {
            log.warn("No active product providers available for query: {}", query.getQuery());
            return List.of();
        }

        Map<ProductProvider, CompletableFuture<List<ProductOffer>>> futures = new HashMap<>();
        for (ProductProvider provider : activeProviders) {
            futures.put(provider, provider.search(query));
        }

        List<ProductOffer> allOffers = new ArrayList<>();
        for (Map.Entry<ProductProvider, CompletableFuture<List<ProductOffer>>> entry : futures.entrySet()) {
            try {
                List<ProductOffer> offers = entry.getValue().get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
                allOffers.addAll(offers);
                log.debug("Provider {} returned {} offers", entry.getKey().getProviderName(), offers.size());
            } catch (TimeoutException e) {
                log.warn("Provider {} timed out after {}ms", entry.getKey().getProviderName(), TIMEOUT.toMillis());
                entry.getValue().cancel(true);
            } catch (Exception e) {
                log.error("Provider {} failed: {}", entry.getKey().getProviderName(), e.getMessage());
            }
        }

        for (ProductOffer offer : allOffers) {
            if (offer.getScore() == 0.0) {
                double score = scoringStrategy.calculateScore(offer);
            }
        }

        return allOffers.stream()
                .sorted(Comparator.comparingDouble(ProductOffer::getScore).reversed())
                .limit(MAX_RESULTS)
                .toList();
    }
}
