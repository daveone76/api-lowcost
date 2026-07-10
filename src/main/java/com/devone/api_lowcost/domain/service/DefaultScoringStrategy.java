package com.devone.api_lowcost.domain.service;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.port.ScoringStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DefaultScoringStrategy implements ScoringStrategy {

    private static final BigDecimal MAX_PRICE_WEIGHT = BigDecimal.valueOf(50);
    private static final BigDecimal DISCOUNT_WEIGHT = BigDecimal.valueOf(20);
    private static final BigDecimal AVAILABILITY_WEIGHT = BigDecimal.valueOf(15);
    private static final BigDecimal PROMOTIONS_WEIGHT = BigDecimal.valueOf(10);
    private static final BigDecimal SHIPPING_WEIGHT = BigDecimal.valueOf(5);

    @Override
    public double calculateScore(ProductOffer offer) {
        BigDecimal priceScore = calculatePriceScore(offer);
        BigDecimal discountScore = calculateDiscountScore(offer);
        BigDecimal availabilityScore = calculateAvailabilityScore(offer);
        BigDecimal promotionsScore = calculatePromotionsScore(offer);
        BigDecimal shippingScore = calculateShippingScore(offer);

        return priceScore
                .add(discountScore)
                .add(availabilityScore)
                .add(promotionsScore)
                .add(shippingScore)
                .doubleValue();
    }

    private BigDecimal calculatePriceScore(ProductOffer offer) {
        if (offer.getFinalPrice() == null || offer.getFinalPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal normalized = BigDecimal.valueOf(100)
                .subtract(offer.getFinalPrice().min(BigDecimal.valueOf(100)));
        return MAX_PRICE_WEIGHT.multiply(normalized).divide(BigDecimal.valueOf(100));
    }

    private BigDecimal calculateDiscountScore(ProductOffer offer) {
        if (offer.getOriginalPrice() == null
                || offer.getFinalPrice() == null
                || offer.getOriginalPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal savings = offer.getOriginalPrice().subtract(offer.getFinalPrice());
        if (savings.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal discountPct = savings.multiply(BigDecimal.valueOf(100))
                .divide(offer.getOriginalPrice(), 2, java.math.RoundingMode.HALF_UP);
        return DISCOUNT_WEIGHT.multiply(discountPct).divide(BigDecimal.valueOf(100));
    }

    private BigDecimal calculateAvailabilityScore(ProductOffer offer) {
        return offer.isAvailable() ? AVAILABILITY_WEIGHT : BigDecimal.ZERO;
    }

    private BigDecimal calculatePromotionsScore(ProductOffer offer) {
        BigDecimal score = BigDecimal.ZERO;
        List<String> coupons = offer.getCouponUrls();
        if (coupons != null && !coupons.isEmpty()) {
            score = score.add(PROMOTIONS_WEIGHT.divide(BigDecimal.valueOf(2)));
        }
        List<String> bankPromos = offer.getBankPromotions();
        if (bankPromos != null && !bankPromos.isEmpty()) {
            score = score.add(PROMOTIONS_WEIGHT.divide(BigDecimal.valueOf(2)));
        }
        return score;
    }

    private BigDecimal calculateShippingScore(ProductOffer offer) {
        if (offer.getShippingCost() == null) {
            return SHIPPING_WEIGHT.divide(BigDecimal.valueOf(2));
        }
        if (offer.getShippingCost().compareTo(BigDecimal.ZERO) <= 0) {
            return SHIPPING_WEIGHT;
        }
        return BigDecimal.ZERO;
    }
}
