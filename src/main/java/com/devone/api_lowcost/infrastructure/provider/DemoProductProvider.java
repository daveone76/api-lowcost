package com.devone.api_lowcost.infrastructure.provider;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;
import com.devone.api_lowcost.domain.port.ProductProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Component
public class DemoProductProvider implements ProductProvider {

    private static final Logger log = LoggerFactory.getLogger(DemoProductProvider.class);

    private final boolean enabled;

    public DemoProductProvider(
            @Value("${api-lowcost.providers.demo.enabled:true}") boolean enabled
    ) {
        this.enabled = enabled;
    }

    @Override
    public CompletableFuture<List<ProductOffer>> search(SearchQuery query) {
        return CompletableFuture.supplyAsync(() -> {
            simulateLatency();
            return generateDemoOffers(query);
        });
    }

    @Override
    public String getProviderName() {
        return "demo";
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    private void simulateLatency() {
        try {
            Thread.sleep(300 + new Random().nextInt(700));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private List<ProductOffer> generateDemoOffers(SearchQuery query) {
        Random random = new Random(query.getQuery().hashCode());
        String baseName = query.getQuery();

        return List.of(
                createOffer(baseName, "Amazon " + query.getRegion(), 100 + random.nextInt(200),
                        0, "USD", "https://amazon." + query.getRegion().toLowerCase() + "/dp/demo1",
                        true, 15, List.of("https://amazon." + query.getRegion().toLowerCase() + "/coupons"),
                        List.of("Banco XYZ: 15% off with credit card"), random),
                createOffer(baseName, "MercadoLibre " + query.getRegion(), 110 + random.nextInt(180),
                        10, "USD", "https://mercadolibre." + query.getRegion().toLowerCase() + "/item/demo2",
                        true, 0, List.of("https://mercadolibre." + query.getRegion().toLowerCase() + "/promotions"),
                        List.of("Banco ABC: 3 monthly installments no interest"), random),
                createOffer(baseName, "Walmart " + query.getRegion(), 95 + random.nextInt(150),
                        5, "USD", "https://walmart." + query.getRegion().toLowerCase() + "/ip/demo3",
                        true, 10, List.of(),
                        List.of("Banco DEF: 10% cashback"), random),
                createOffer(baseName, "Best Buy " + query.getRegion(), 120 + random.nextInt(160),
                        0, "USD", "https://bestbuy." + query.getRegion().toLowerCase() + "/product/demo4",
                        false, 5, List.of(),
                        List.of(), random)
        );
    }

    private ProductOffer createOffer(String productName, String store, double basePrice,
                                     double priceVariation, String currency, String url,
                                     boolean available, int discountPct, List<String> coupons,
                                     List<String> promotions, Random random) {
        BigDecimal originalPrice = BigDecimal.valueOf(basePrice + priceVariation)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalPrice = originalPrice
                .multiply(BigDecimal.valueOf(100 - discountPct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        double score = 50 + random.nextInt(50);

        return ProductOffer.builder()
                .productName(productName)
                .storeName(store)
                .originalPrice(originalPrice)
                .finalPrice(finalPrice)
                .currency(currency)
                .shippingCost(BigDecimal.valueOf(random.nextDouble() * 20).setScale(2, RoundingMode.HALF_UP))
                .available(available)
                .productUrl(url)
                .couponUrls(coupons)
                .bankPromotions(promotions)
                .dataSource(getProviderName())
                .lastUpdated(Instant.now())
                .score(score)
                .thumbnailUrl("https://via.placeholder.com/150")
                .build();
    }
}
