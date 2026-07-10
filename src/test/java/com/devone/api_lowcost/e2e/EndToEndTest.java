package com.devone.api_lowcost.e2e;

import com.devone.api_lowcost.infrastructure.security.ApiKeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EndToEndTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ApiKeyService apiKeyService;

    private String baseUrl;
    private String apiKey;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1";
        apiKey = apiKeyService.createKey("admin", "change-me-in-production");
    }

    @Test
    void fullSearchFlow_ShouldReturnResults() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String requestBody = """
                {
                    "query": "iPhone 15",
                    "region": "MX"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/search", request, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("iPhone 15"));
        assertTrue(response.getBody().contains("offers"));
        assertTrue(response.getBody().contains("region"));
        assertTrue(response.getBody().contains("MX"));
    }

    @Test
    void authFlow_ShouldReturnApiKey() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String authBody = """
                {
                    "username": "admin",
                    "password": "change-me-in-production"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(authBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/auth/api-key", request, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("ak_"));
        assertTrue(response.getBody().contains("API Key generated successfully"));
    }

    @Test
    void healthEndpoint_ShouldReturnOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/health", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("OK", response.getBody());
    }

    @Test
    void searchWithoutApiKey_ShouldReturnUnauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String requestBody = """
                {
                    "query": "laptop",
                    "region": "US"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/search", request, String.class);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void searchWithInvalidApiKey_ShouldReturnUnauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", "ak_invalid");
        headers.setContentType(MediaType.APPLICATION_JSON);

        String requestBody = """
                {
                    "query": "laptop",
                    "region": "US"
                }
                """;

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/search", request, String.class);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
