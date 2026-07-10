package com.devone.api_lowcost.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Product search request")
public class SearchRequest {

    @NotBlank(message = "Product query is required")
    @Schema(description = "Product name, URL, or search text", example = "iPhone 15 128GB")
    private String query;

    @Schema(description = "Region code (ISO 3166-1 alpha-2). Auto-detected from IP if not provided", example = "MX")
    private String region;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
}
