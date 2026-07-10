package com.devone.api_lowcost.domain.port;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface ProductProvider {

    CompletableFuture<List<ProductOffer>> search(SearchQuery query);

    String getProviderName();

    boolean isEnabled();
}
