# API Lowcost

REST API for product price comparison. Search for the best purchase alternatives across multiple stores for a specific region. Uses **real web scraping** by default — no API keys required.

## Features

- Real product search via Google Shopping scraping (no API key needed)
- Auto-detection of user region via IP (ip-api.com)
- Price comparison across multiple providers
- Scoring and ranking of offers
- Coupons and bank promotions when available
- API Key authentication
- Rate limiting (configurable)
- Security headers (HSTS, X-Frame-Options, X-Content-Type-Options)
- Async provider calls with configurable timeouts
- OpenAPI / Swagger documentation

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        Controllers                          │
│        AuthController     ProductController                  │
│        GlobalExceptionHandler                                │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                     Application / Services                   │
│              ProductSearchService  DefaultScoringStrategy     │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                        Domain (Ports)                        │
│     ProductProvider (interface)   RegionDetector (interface) │
│     ApiKeyRepository (interface)  ScoringStrategy (interface)│
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                     Infrastructure                           │
│  Providers: WebScraping (default), SerpAPI, Demo             │
│  Region: IpApiRegionDetector, HeaderRegionDetector           │
│  Security: ApiKeyService, RateLimitingFilter, AuthFilter     │
└─────────────────────────────────────────────────────────────┘
```

### Layers

| Layer | Responsibility |
|---|---|
| **Controller** | HTTP endpoints, request validation, response formatting |
| **Domain/Service** | Business logic, scoring, provider orchestration |
| **Domain/Port** | Interfaces/contracts for external dependencies |
| **Infrastructure** | Implementations: providers, security, region detection |
| **Config** | Spring configuration, security, OpenAPI |

### SOLID Principles

- **S** - Each class has a single responsibility
- **O** - New providers via `ProductProvider` interface, no existing code changes
- **L** - All provider implementations are substitutable
- **I** - Small, focused interfaces (`ProductProvider`, `RegionDetector`)
- **A** - Interface Segregation: each interface has a minimal set of methods
- **D** - Domain depends on interfaces, not implementations

## Prerequisites

- Java 17+
- Docker (optional, for containerized execution)

## Quick Start

```bash
# Copy and edit environment (optional, defaults work for dev)
cp .env.example .env

# Run
./gradlew bootRun
```

The API starts at `http://localhost:8080`.

## Docker

```bash
# Create .env file with your credentials
echo "ADMIN_USERNAME=admin" > .env
echo "ADMIN_PASSWORD=your-strong-password" >> .env

# Build and run
docker compose up --build

# Or build manually
docker build -t api-lowcost .
docker run -p 8080:8080 --env-file .env api-lowcost
```

## Environment Variables

| Variable | Default | Required | Description |
|---|---|---|---|
| `ADMIN_USERNAME` | `admin` | No | Admin username for API Key generation |
| `ADMIN_PASSWORD` | `change-me-in-production` | No | Admin password for API Key generation |
| `PORT` | `8080` | No | Server port |
| `RATE_LIMIT_MAX` | `20` | No | Max requests per window per client |
| `RATE_LIMIT_WINDOW` | `60` | No | Rate limit window in seconds |
| `CORS_ORIGINS` | `*` | No | Allowed CORS origins (comma-separated) |
| `WEB_SCRAPING_ENABLED` | `true` | No | Enable web scraping provider |
| `DEMO_PROVIDER_ENABLED` | `false` | No | Enable demo provider (simulated data) |
| `SERPAPI_ENABLED` | `false` | No | Enable SerpAPI provider |
| `SERPAPI_API_KEY` | `` | No | SerpAPI API key |
| `REGION_TIMEOUT` | `2s` | No | Timeout for IP geolocation service |
| `LOG_LEVEL` | `INFO` | No | Application log level |

> **⚠️ Production**: Always set `ADMIN_USERNAME` and `ADMIN_PASSWORD` via environment variables. Do not rely on defaults.

## API Endpoints

All endpoints are prefixed with `/api/v1`.

### Authentication

**POST /api/v1/auth/api-key**

Request:
```json
{
    "username": "admin",
    "password": "change-me-in-production"
}
```

Response:
```json
{
    "apiKey": "ak_abc123def456...",
    "username": "admin",
    "message": "API Key generated successfully"
}
```

### Product Search

**POST /api/v1/search**

Headers: `X-API-Key: ak_abc123def456...`

Request:
```json
{
    "query": "iPhone 15 128GB",
    "region": "MX"
}
```

Region is optional. If omitted, it will be auto-detected from the IP.

Response:
```json
{
    "query": "iPhone 15 128GB",
    "region": "MX",
    "totalResults": 4,
    "offers": [
        {
            "productName": "iPhone 15 128GB",
            "storeName": "Amazon",
            "originalPrice": 18999.00,
            "finalPrice": 18999.00,
            "currency": "MXN",
            "shippingCost": 0.00,
            "available": true,
            "productUrl": "https://www.amazon.com.mx/...",
            "couponUrls": [],
            "bankPromotions": [],
            "thumbnailUrl": "https://...",
            "dataSource": "web-scraping",
            "lastUpdated": "2025-07-10T12:00:00.000Z",
            "score": 75.0
        }
    ]
}
```

### Health Check

**GET /api/v1/health**

Response: `OK`

## Error Responses

All errors follow a uniform format:

```json
{
    "timestamp": "2025-07-10T12:00:00.000Z",
    "status": 400,
    "error": "VALIDATION_ERROR",
    "message": "Invalid request parameters",
    "path": "/api/v1/search",
    "details": ["query: Product query is required"]
}
```

Error codes:
- `400 BAD_REQUEST` / `VALIDATION_ERROR` - Invalid input
- `401 UNAUTHORIZED` - Missing or invalid API Key
- `429 TOO_MANY_REQUESTS` - Rate limit exceeded
- `500 INTERNAL_ERROR` - Unexpected server error

## Rate Limiting

The API applies rate limiting per API key (or per IP for unauthenticated requests):

- Default: **20 requests per 60 seconds** per client
- Configure via `RATE_LIMIT_MAX` and `RATE_LIMIT_WINDOW`
- Exceeded requests receive HTTP 429 with a JSON error body

## Providers

| Provider | Default | Requires | Description |
|---|---|---|---|
| **WebScraping** | Enabled | Nothing | Scrapes Google Shopping for real results |
| **SerpAPI** | Disabled | `SERPAPI_API_KEY` | More reliable Google Shopping API |
| **Demo** | Disabled | Nothing | Returns simulated data for testing |

### Web Scraping Provider (Default)

Uses Jsoup to scrape Google Shopping results directly. No API key needed. Works with `?gl=REGION` parameter for localized results.

### SerpAPI Provider

For production use with higher reliability, enable SerpAPI:

```bash
export SERPAPI_ENABLED=true
export SERPAPI_API_KEY=your_key_here
```

Get a free API key at [serpapi.com](https://serpapi.com) (100 free searches/month).

## Security

### Authentication
- API Key-based auth via `X-API-Key` header
- Keys are generated via `POST /api/v1/auth/api-key` with username/password
- Passwords hashed with SHA-256 + random salt

### Headers
- `Strict-Transport-Security` (HSTS) enabled
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`

### Rate Limiting
- Per-key and per-IP rate limiting
- Configurable window and max requests

### Best Practices
- Change `ADMIN_PASSWORD` in production
- Set `CORS_ORIGINS` to specific domains in production
- Use HTTPS via reverse proxy (nginx, Caddy, etc.)
- Never commit `.env` files to the repository

## Adding a New Provider

1. Create a class implementing `ProductProvider` interface:

```java
@Component
public class MyCustomProvider implements ProductProvider {

    @Override
    public CompletableFuture<List<ProductOffer>> search(SearchQuery query) {
        // Call external API, parse results, return offers
    }

    @Override
    public String getProviderName() {
        return "my-custom-provider";
    }

    @Override
    public boolean isEnabled() {
        return true; // Use configuration property
    }
}
```

2. Add configuration in `application.yaml`:

```yaml
api-lowcost:
  providers:
    my-custom-provider:
      enabled: ${MY_PROVIDER_ENABLED:false}
      api-key: ${MY_PROVIDER_API_KEY:}
```

3. That's it. `ProductSearchService` auto-discovers all `ProductProvider` beans and uses them.

## Tests

```bash
# Run all tests
./gradlew test

# Run unit tests only
./gradlew test --tests "com.devone.api_lowcost.unit.*"

# Run integration tests
./gradlew test --tests "com.devone.api_lowcost.integration.*"

# Run end-to-end tests
./gradlew test --tests "com.devone.api_lowcost.e2e.*"
```

## Tech Stack

| Component | Technology |
|---|---|
| Framework | Spring Boot 3.5 |
| Language | Java 17 |
| Auth | API Key (custom, no JWT) |
| Async | CompletableFuture + ThreadPoolTaskExecutor |
| HTTP Client | WebClient (reactive) |
| Web Scraping | Jsoup 1.19 |
| Documentation | OpenAPI / Swagger UI |
| Testing | JUnit 5, Mockito, MockMvc, TestRestTemplate |
| Container | Docker (multi-stage, distroless) |

## License

MIT
