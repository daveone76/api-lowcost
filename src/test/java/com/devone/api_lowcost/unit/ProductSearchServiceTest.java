package com.devone.api_lowcost.unit;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;
import com.devone.api_lowcost.domain.port.ProductProvider;
import com.devone.api_lowcost.domain.port.ScoringStrategy;
import com.devone.api_lowcost.domain.service.ProductSearchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductSearchServiceTest {

    @Mock
    private ProductProvider provider1;

    @Mock
    private ProductProvider provider2;

    @Mock
    private ScoringStrategy scoringStrategy;

    @Test
    void shouldReturnResultsFromProviders() {
        when(provider1.isEnabled()).thenReturn(true);
        when(provider2.isEnabled()).thenReturn(true);
        when(provider1.getProviderName()).thenReturn("provider1");
        when(provider2.getProviderName()).thenReturn("provider2");
        when(provider1.search(any())).thenReturn(CompletableFuture.completedFuture(
                List.of(createOffer("Product A", 100))));
        when(provider2.search(any())).thenReturn(CompletableFuture.completedFuture(
                List.of(createOffer("Product B", 80))));
        when(scoringStrategy.calculateScore(any())).thenReturn(50.0);

        ProductSearchService service = new ProductSearchService(
                List.of(provider1, provider2), scoringStrategy);

        List<ProductOffer> results = service.search(new SearchQuery("test", "US"));

        assertFalse(results.isEmpty());
        verify(provider1).search(any());
        verify(provider2).search(any());
    }

    @Test
    void shouldHandleProviderFailure() {
        when(provider1.isEnabled()).thenReturn(true);
        when(provider1.getProviderName()).thenReturn("provider1");
        when(provider1.search(any())).thenReturn(CompletableFuture.failedFuture(
                new RuntimeException("Provider failed")));

        ProductSearchService service = new ProductSearchService(
                List.of(provider1), scoringStrategy);

        List<ProductOffer> results = service.search(new SearchQuery("test", "US"));
        assertTrue(results.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenNoProvidersEnabled() {
        when(provider1.isEnabled()).thenReturn(false);

        ProductSearchService service = new ProductSearchService(
                List.of(provider1), scoringStrategy);

        List<ProductOffer> results = service.search(new SearchQuery("test", "US"));
        assertTrue(results.isEmpty());
    }

    @Test
    void shouldLimitResults() {
        when(provider1.isEnabled()).thenReturn(true);
        when(provider1.getProviderName()).thenReturn("provider1");
        when(provider1.search(any())).thenReturn(CompletableFuture.completedFuture(
                List.of(
                        createOffer("A", 100),
                        createOffer("B", 90),
                        createOffer("C", 80),
                        createOffer("D", 70),
                        createOffer("E", 60)
                )));
        when(scoringStrategy.calculateScore(any())).thenReturn(50.0);

        ProductSearchService service = new ProductSearchService(
                List.of(provider1), scoringStrategy);

        List<ProductOffer> results = service.search(new SearchQuery("test", "US"));
        assertTrue(results.size() <= 4);
    }

    private ProductOffer createOffer(String name, double price) {
        return ProductOffer.builder()
                .productName(name)
                .storeName("Store")
                .originalPrice(BigDecimal.valueOf(price))
                .finalPrice(BigDecimal.valueOf(price))
                .currency("USD")
                .available(true)
                .build();
    }
}
