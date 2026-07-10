package com.devone.api_lowcost.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class ProductOffer {

    private final String productName;
    private final String storeName;
    private final BigDecimal originalPrice;
    private final BigDecimal finalPrice;
    private final String currency;
    private final BigDecimal shippingCost;
    private final boolean available;
    private final String productUrl;
    private final List<String> couponUrls;
    private final List<String> bankPromotions;
    private final String dataSource;
    private final Instant lastUpdated;
    private final double score;
    private final String thumbnailUrl;

    private ProductOffer(Builder builder) {
        this.productName = builder.productName;
        this.storeName = builder.storeName;
        this.originalPrice = builder.originalPrice;
        this.finalPrice = builder.finalPrice;
        this.currency = builder.currency;
        this.shippingCost = builder.shippingCost;
        this.available = builder.available;
        this.productUrl = builder.productUrl;
        this.couponUrls = builder.couponUrls;
        this.bankPromotions = builder.bankPromotions;
        this.dataSource = builder.dataSource;
        this.lastUpdated = builder.lastUpdated;
        this.score = builder.score;
        this.thumbnailUrl = builder.thumbnailUrl;
    }

    public String getProductName() { return productName; }
    public String getStoreName() { return storeName; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public BigDecimal getFinalPrice() { return finalPrice; }
    public String getCurrency() { return currency; }
    public BigDecimal getShippingCost() { return shippingCost; }
    public boolean isAvailable() { return available; }
    public String getProductUrl() { return productUrl; }
    public List<String> getCouponUrls() { return couponUrls; }
    public List<String> getBankPromotions() { return bankPromotions; }
    public String getDataSource() { return dataSource; }
    public Instant getLastUpdated() { return lastUpdated; }
    public double getScore() { return score; }
    public String getThumbnailUrl() { return thumbnailUrl; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String productName;
        private String storeName;
        private BigDecimal originalPrice;
        private BigDecimal finalPrice;
        private String currency;
        private BigDecimal shippingCost = BigDecimal.ZERO;
        private boolean available = true;
        private String productUrl;
        private List<String> couponUrls = List.of();
        private List<String> bankPromotions = List.of();
        private String dataSource;
        private Instant lastUpdated = Instant.now();
        private double score;
        private String thumbnailUrl;

        public Builder productName(String productName) { this.productName = productName; return this; }
        public Builder storeName(String storeName) { this.storeName = storeName; return this; }
        public Builder originalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; return this; }
        public Builder finalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder shippingCost(BigDecimal shippingCost) { this.shippingCost = shippingCost; return this; }
        public Builder available(boolean available) { this.available = available; return this; }
        public Builder productUrl(String productUrl) { this.productUrl = productUrl; return this; }
        public Builder couponUrls(List<String> couponUrls) { this.couponUrls = couponUrls; return this; }
        public Builder bankPromotions(List<String> bankPromotions) { this.bankPromotions = bankPromotions; return this; }
        public Builder dataSource(String dataSource) { this.dataSource = dataSource; return this; }
        public Builder lastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; return this; }
        public Builder score(double score) { this.score = score; return this; }
        public Builder thumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; return this; }

        public ProductOffer build() {
            if (finalPrice == null) {
                finalPrice = originalPrice;
            }
            return new ProductOffer(this);
        }
    }
}
