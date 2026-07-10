package com.devone.api_lowcost.domain.port;

import com.devone.api_lowcost.domain.model.ProductOffer;

public interface ScoringStrategy {

    double calculateScore(ProductOffer offer);
}
