package com.devone.api_lowcost.mapper;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.dto.response.ProductOfferResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductOfferMapper {

    public ProductOfferResponse toResponse(ProductOffer offer) {
        ProductOfferResponse response = new ProductOfferResponse();
        response.setProductName(offer.getProductName());
        response.setStoreName(offer.getStoreName());
        response.setOriginalPrice(offer.getOriginalPrice());
        response.setFinalPrice(offer.getFinalPrice());
        response.setCurrency(offer.getCurrency());
        response.setShippingCost(offer.getShippingCost());
        response.setAvailable(offer.isAvailable());
        response.setProductUrl(offer.getProductUrl());
        response.setCouponUrls(offer.getCouponUrls());
        response.setBankPromotions(offer.getBankPromotions());
        response.setThumbnailUrl(offer.getThumbnailUrl());
        response.setDataSource(offer.getDataSource());
        response.setLastUpdated(offer.getLastUpdated());
        response.setScore(offer.getScore());
        return response;
    }
}
