package com.devone.api_lowcost.controller;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;
import com.devone.api_lowcost.domain.service.ProductSearchService;
import com.devone.api_lowcost.dto.request.SearchRequest;
import com.devone.api_lowcost.dto.response.ProductOfferResponse;
import com.devone.api_lowcost.dto.response.SearchResponse;
import com.devone.api_lowcost.infrastructure.region.CompositeRegionDetector;
import com.devone.api_lowcost.mapper.ProductOfferMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Products", description = "Product search and price comparison endpoints")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductSearchService searchService;
    private final CompositeRegionDetector regionDetector;
    private final ProductOfferMapper offerMapper;

    public ProductController(ProductSearchService searchService,
                             CompositeRegionDetector regionDetector,
                             ProductOfferMapper offerMapper) {
        this.searchService = searchService;
        this.regionDetector = regionDetector;
        this.offerMapper = offerMapper;
    }

    @PostMapping("/search")
    @Operation(summary = "Search for product offers",
            description = "Search for the best purchase alternatives for a product in a specific region")
    @ApiResponse(responseCode = "200", description = "Search results",
            content = @Content(schema = @Schema(implementation = SearchResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "401", description = "Missing or invalid API Key")
    public ResponseEntity<SearchResponse> search(
            @Valid @RequestBody SearchRequest request,
            @Parameter(hidden = true) HttpServletRequest httpRequest) {

        String region = resolveRegion(request, httpRequest);
        log.info("Search request: query='{}', region='{}'", request.getQuery(), region);

        SearchQuery query = new SearchQuery(request.getQuery(), region);
        List<ProductOffer> offers = searchService.search(query);

        List<ProductOfferResponse> offerResponses = offers.stream()
                .map(offerMapper::toResponse)
                .toList();

        SearchResponse response = new SearchResponse();
        response.setQuery(request.getQuery());
        response.setRegion(region);
        response.setTotalResults(offerResponses.size());
        response.setOffers(offerResponses);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Simple health check endpoint")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    private String resolveRegion(SearchRequest request, HttpServletRequest httpRequest) {
        if (request.getRegion() != null && !request.getRegion().isBlank()) {
            return request.getRegion().toUpperCase();
        }
        return regionDetector.detectRegion(httpRequest).orElse("US");
    }
}
