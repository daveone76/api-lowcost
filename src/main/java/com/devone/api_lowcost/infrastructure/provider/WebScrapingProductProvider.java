package com.devone.api_lowcost.infrastructure.provider;

import com.devone.api_lowcost.domain.model.ProductOffer;
import com.devone.api_lowcost.domain.model.SearchQuery;
import com.devone.api_lowcost.domain.port.ProductProvider;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class WebScrapingProductProvider implements ProductProvider {

    private static final Logger log = LoggerFactory.getLogger(WebScrapingProductProvider.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final int MAX_RETRIES = 2;

    private final boolean enabled;
    private final String userAgent;

    public WebScrapingProductProvider(
            @Value("${api-lowcost.providers.web-scraping.enabled:true}") boolean enabled,
            @Value("${api-lowcost.providers.web-scraping.user-agent:}") String userAgent
    ) {
        this.enabled = enabled;
        this.userAgent = userAgent.isBlank()
                ? "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                : userAgent;
    }

    @Override
    public CompletableFuture<List<ProductOffer>> search(SearchQuery query) {
        return CompletableFuture.supplyAsync(() -> {
            List<ProductOffer> offers = new ArrayList<>();
            Exception lastError = null;

            for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
                try {
                    offers = scrapeGoogleShopping(query);
                    if (!offers.isEmpty()) {
                        return offers;
                    }
                } catch (Exception e) {
                    lastError = e;
                    log.warn("Attempt {} failed for query '{}': {}", attempt + 1, query.getQuery(), e.getMessage());
                    try {
                        Thread.sleep(1000L * (attempt + 1));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            if (lastError != null) {
                log.error("All attempts failed for query '{}': {}", query.getQuery(), lastError.getMessage());
            }
            return offers;
        });
    }

    private List<ProductOffer> scrapeGoogleShopping(SearchQuery query) throws Exception {
        String url = String.format("https://www.google.com/search?tbm=shop&q=%s&gl=%s&hl=%s",
                java.net.URLEncoder.encode(query.getQuery(), "UTF-8"),
                query.getRegion(),
                resolveLanguage(query.getRegion()));

        Document doc = Jsoup.connect(url)
                .userAgent(userAgent)
                .timeout((int) TIMEOUT.toMillis())
                .header("Accept-Language", resolveLanguage(query.getRegion()))
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .get();

        return parseResults(doc, query);
    }

    private List<ProductOffer> parseResults(Document doc, SearchQuery query) {
        List<ProductOffer> offers = new ArrayList<>();

        Elements results = doc.select("[data-ved] > div > div");
        if (results.isEmpty()) {
            results = doc.select(".sh-dgr__content");
        }
        if (results.isEmpty()) {
            results = doc.select("[class*='sh-dgr']");
        }
        if (results.isEmpty()) {
            results = doc.select("div[role='listitem']");
        }

        for (Element result : results) {
            try {
                ProductOffer offer = parseSingleResult(result, query);
                if (offer != null) {
                    offers.add(offer);
                }
            } catch (Exception e) {
                log.debug("Failed to parse a result element: {}", e.getMessage());
            }
        }

        return offers;
    }

    private ProductOffer parseSingleResult(Element element, SearchQuery query) {
        String title = extractText(element, "h3, .sh-t__title, [role='heading'], a[aria-label]");
        String priceText = extractText(element, ".b8lEg, .a8Pemb, .sh-pr__price, [class*='price']");
        String store = extractText(element, ".aULzUe, .sh-np__seller-container, [class*='seller']");
        String link = extractLink(element);
        String thumbnail = extractThumbnail(element);

        if (title == null || title.isBlank()) {
            title = extractAttribute(element, "a[aria-label]", "aria-label");
            if (title != null) {
                title = title.replaceAll("^\\d+\\.\\s*", "").trim();
            }
        }
        if (title == null || title.isBlank()) {
            return null;
        }

        String currency = "USD";
        BigDecimal price = BigDecimal.ZERO;
        if (priceText != null && !priceText.isBlank()) {
            priceText = priceText.replaceAll("[^0-9.,$€£¥]", "").trim();
            currency = detectCurrency(priceText);
            priceText = priceText.replaceAll("[^0-9.,]", "");
            price = parsePrice(priceText);
        }

        if (store == null || store.isBlank()) {
            store = extractAttribute(element, "a[href*='shopee'], a[href*='amazon'], a[href*='mercadolibre'], a[href*='walmart']", "href");
            if (store != null) {
                store = extractDomain(store);
            }
        }
        if (store == null || store.isBlank()) {
            store = "Online Store";
        }

        return ProductOffer.builder()
                .productName(title.length() > 200 ? title.substring(0, 200) : title)
                .storeName(store)
                .originalPrice(price)
                .finalPrice(price)
                .currency(currency)
                .shippingCost(BigDecimal.ZERO)
                .available(true)
                .productUrl(link != null ? link : "")
                .couponUrls(List.of())
                .bankPromotions(List.of())
                .dataSource(getProviderName())
                .lastUpdated(Instant.now())
                .thumbnailUrl(thumbnail != null ? thumbnail : "")
                .build();
    }

    private String extractText(Element parent, String cssQuery) {
        Elements elements = parent.select(cssQuery);
        for (Element el : elements) {
            String text = el.ownText();
            if (text != null && !text.isBlank()) {
                return text.trim();
            }
        }
        return null;
    }

    private String extractAttribute(Element parent, String cssQuery, String attribute) {
        Elements elements = parent.select(cssQuery);
        for (Element el : elements) {
            String value = el.attr(attribute);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private String extractLink(Element element) {
        String link = extractAttribute(element, "a[href]", "href");
        if (link != null && link.startsWith("/")) {
            link = "https://www.google.com" + link;
        }
        if (link != null && link.startsWith("http")) {
            return link;
        }
        if (element.tagName().equals("a")) {
            String href = element.attr("href");
            if (href.startsWith("http")) {
                return href;
            }
        }
        return null;
    }

    private String extractThumbnail(Element element) {
        String imgSrc = extractAttribute(element, "img[src]", "src");
        if (imgSrc != null && imgSrc.startsWith("http")) {
            return imgSrc;
        }
        return extractAttribute(element, "img[data-src]", "data-src");
    }

    private BigDecimal parsePrice(String priceText) {
        if (priceText == null || priceText.isBlank()) return BigDecimal.ZERO;
        String cleaned = priceText.replaceAll("[^0-9.]", "");
        try {
            BigDecimal price = new BigDecimal(cleaned);
            if (price.compareTo(BigDecimal.valueOf(1_000_000)) > 0) {
                price = price.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
            return price;
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private String detectCurrency(String priceText) {
        if (priceText == null) return "USD";
        if (priceText.contains("€")) return "EUR";
        if (priceText.contains("£")) return "GBP";
        if (priceText.contains("¥")) return "JPY";
        if (priceText.contains("$")) return "USD";
        return "USD";
    }

    private String extractDomain(String url) {
        if (url == null) return "Online Store";
        try {
            String domain = new java.net.URL(url).getHost();
            domain = domain.replace("www.", "");
            int dot = domain.lastIndexOf('.');
            if (dot > 0) {
                domain = domain.substring(0, dot);
            }
            return domain.substring(0, 1).toUpperCase() + domain.substring(1);
        } catch (Exception e) {
            return "Online Store";
        }
    }

    private String resolveLanguage(String region) {
        return switch (region.toUpperCase()) {
            case "MX", "ES", "AR", "CO", "CL", "PE" -> "es";
            case "BR" -> "pt";
            case "FR" -> "fr";
            case "DE" -> "de";
            case "IT" -> "it";
            case "JP" -> "ja";
            default -> "en";
        };
    }

    @Override
    public String getProviderName() {
        return "web-scraping";
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
