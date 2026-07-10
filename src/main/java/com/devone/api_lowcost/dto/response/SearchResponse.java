package com.devone.api_lowcost.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Product search response")
public class SearchResponse {

    @Schema(description = "Original search query", example = "iPhone 15 128GB")
    private String query;

    @Schema(description = "Region used for the search", example = "MX")
    private String region;

    @Schema(description = "Number of offers returned", example = "4")
    private int totalResults;

    @Schema(description = "List of product offers")
    private List<ProductOfferResponse> offers;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public int getTotalResults() { return totalResults; }
    public void setTotalResults(int totalResults) { this.totalResults = totalResults; }
    public List<ProductOfferResponse> getOffers() { return offers; }
    public void setOffers(List<ProductOfferResponse> offers) { this.offers = offers; }
}
