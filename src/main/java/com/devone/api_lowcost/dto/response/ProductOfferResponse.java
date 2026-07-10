package com.devone.api_lowcost.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "Product offer from a store")
public class ProductOfferResponse {

    @Schema(description = "Product name", example = "iPhone 15 128GB Blue")
    private String productName;

    @Schema(description = "Store name", example = "Amazon MX")
    private String storeName;

    @Schema(description = "Original price before discounts", example = "18999.00")
    private BigDecimal originalPrice;

    @Schema(description = "Final price after discounts", example = "16999.00")
    private BigDecimal finalPrice;

    @Schema(description = "Currency code (ISO 4217)", example = "MXN")
    private String currency;

    @Schema(description = "Shipping cost. 0 if free shipping", example = "0.00")
    private BigDecimal shippingCost;

    @Schema(description = "Whether the product is available", example = "true")
    private boolean available;

    @Schema(description = "Product URL", example = "https://amazon.com.mx/dp/B0ABC123")
    private String productUrl;

    @Schema(description = "URLs for valid coupons and promotions")
    private List<String> couponUrls;

    @Schema(description = "Available bank promotions")
    private List<String> bankPromotions;

    @Schema(description = "Thumbnail image URL")
    private String thumbnailUrl;

    @Schema(description = "Data source name", example = "serpapi")
    private String dataSource;

    @Schema(description = "When the data was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant lastUpdated;

    @Schema(description = "Score for ranking (higher is better)", example = "85.5")
    private double score;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public BigDecimal getFinalPrice() { return finalPrice; }
    public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getShippingCost() { return shippingCost; }
    public void setShippingCost(BigDecimal shippingCost) { this.shippingCost = shippingCost; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getProductUrl() { return productUrl; }
    public void setProductUrl(String productUrl) { this.productUrl = productUrl; }
    public List<String> getCouponUrls() { return couponUrls; }
    public void setCouponUrls(List<String> couponUrls) { this.couponUrls = couponUrls; }
    public List<String> getBankPromotions() { return bankPromotions; }
    public void setBankPromotions(List<String> bankPromotions) { this.bankPromotions = bankPromotions; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
