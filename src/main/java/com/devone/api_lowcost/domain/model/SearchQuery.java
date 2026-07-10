package com.devone.api_lowcost.domain.model;

public class SearchQuery {

    private final String query;
    private final String region;

    public SearchQuery(String query, String region) {
        this.query = query;
        this.region = region;
    }

    public String getQuery() { return query; }
    public String getRegion() { return region; }
}
