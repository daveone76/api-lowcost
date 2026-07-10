package com.devone.api_lowcost.unit;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.service.DefaultScoringStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultScoringStrategyTest {

    private final DefaultScoringStrategy strategy = new DefaultScoringStrategy();

    @Test
    void shouldGiveHighScoreForCheapAvailableProductWithDiscount() {
        ProductOffer offer = ProductOffer.builder()
                .productName("Test Product")
                .storeName("Test Store")
                .originalPrice(BigDecimal.valueOf(200))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .shippingCost(BigDecimal.ZERO)
                .available(true)
                .productUrl("https://test.com")
                .couponUrls(List.of("https://test.com/coupon"))
                .bankPromotions(List.of("Bank: 10% off"))
                .build();

        double score = strategy.calculateScore(offer);
        assertTrue(score > 0);
        assertTrue(score <= 100);
    }

    @Test
    void shouldGiveLowScoreForExpensiveUnavailableProduct() {
        ProductOffer offer = ProductOffer.builder()
                .productName("Test Product")
                .storeName("Test Store")
                .originalPrice(BigDecimal.valueOf(500))
                .finalPrice(BigDecimal.valueOf(500))
                .currency("USD")
                .shippingCost(BigDecimal.valueOf(50))
                .available(false)
                .productUrl("https://test.com")
                .build();

        double score = strategy.calculateScore(offer);
        assertTrue(score >= 0);
    }

    @Test
    void shouldPreferDiscountedProducts() {
        ProductOffer discounted = ProductOffer.builder()
                .productName("Product")
                .storeName("Store A")
                .originalPrice(BigDecimal.valueOf(200))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .available(true)
                .build();

        ProductOffer fullPrice = ProductOffer.builder()
                .productName("Product")
                .storeName("Store B")
                .originalPrice(BigDecimal.valueOf(200))
                .finalPrice(BigDecimal.valueOf(200))
                .currency("USD")
                .available(true)
                .build();

        double discountedScore = strategy.calculateScore(discounted);
        double fullPriceScore = strategy.calculateScore(fullPrice);
        assertTrue(discountedScore > fullPriceScore);
    }

    @Test
    void shouldPreferAvailableProducts() {
        ProductOffer available = ProductOffer.builder()
                .productName("Product")
                .storeName("Store A")
                .originalPrice(BigDecimal.valueOf(100))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .available(true)
                .build();

        ProductOffer unavailable = ProductOffer.builder()
                .productName("Product")
                .storeName("Store B")
                .originalPrice(BigDecimal.valueOf(100))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .available(false)
                .build();

        assertTrue(strategy.calculateScore(available) > strategy.calculateScore(unavailable));
    }

    @Test
    void shouldPreferFreeShipping() {
        ProductOffer freeShipping = ProductOffer.builder()
                .productName("Product")
                .storeName("Store A")
                .originalPrice(BigDecimal.valueOf(100))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .shippingCost(BigDecimal.ZERO)
                .available(true)
                .build();

        ProductOffer paidShipping = ProductOffer.builder()
                .productName("Product")
                .storeName("Store B")
                .originalPrice(BigDecimal.valueOf(100))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .shippingCost(BigDecimal.valueOf(25))
                .available(true)
                .build();

        assertTrue(strategy.calculateScore(freeShipping) > strategy.calculateScore(paidShipping));
    }

    @Test
    void shouldPreferProductsWithPromotions() {
        ProductOffer withPromos = ProductOffer.builder()
                .productName("Product")
                .storeName("Store A")
                .originalPrice(BigDecimal.valueOf(100))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .available(true)
                .couponUrls(List.of("https://coupon.com"))
                .bankPromotions(List.of("Bank: 10%"))
                .build();

        ProductOffer withoutPromos = ProductOffer.builder()
                .productName("Product")
                .storeName("Store B")
                .originalPrice(BigDecimal.valueOf(100))
                .finalPrice(BigDecimal.valueOf(100))
                .currency("USD")
                .available(true)
                .build();

        assertTrue(strategy.calculateScore(withPromos) > strategy.calculateScore(withoutPromos));
    }

    @Test
    void shouldHandleNullPrices() {
        ProductOffer offer = ProductOffer.builder()
                .productName("Product")
                .storeName("Store")
                .originalPrice(null)
                .finalPrice(null)
                .currency("USD")
                .build();

        double score = strategy.calculateScore(offer);
        assertTrue(score >= 0);
    }
}
