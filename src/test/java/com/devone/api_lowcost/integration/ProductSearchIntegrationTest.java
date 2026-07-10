package com.devone.api_lowcost.integration;

import com.devone.api_lowcost.infrastructure.security.ApiKeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductSearchIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApiKeyService apiKeyService;

    private String apiKey;

    @BeforeEach
    void setUp() {
        apiKey = apiKeyService.createKey("admin", "change-me-in-production");
    }

    @Test
    void shouldReturnResultsForValidSearch() throws Exception {
        String requestBody = """
                {
                    "query": "laptop",
                    "region": "US"
                }
                """;

        mockMvc.perform(post("/api/v1/search")
                        .header("X-API-Key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.query").value("laptop"))
                .andExpect(jsonPath("$.region").value("US"))
                .andExpect(jsonPath("$.offers").isArray())
                .andExpect(jsonPath("$.totalResults").isNumber());
    }

    @Test
    void shouldRejectRequestWithoutApiKey() throws Exception {
        String requestBody = """
                {
                    "query": "laptop",
                    "region": "US"
                }
                """;

        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectRequestWithInvalidApiKey() throws Exception {
        String requestBody = """
                {
                    "query": "laptop",
                    "region": "US"
                }
                """;

        mockMvc.perform(post("/api/v1/search")
                        .header("X-API-Key", "ak_invalidkey123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectEmptyQuery() throws Exception {
        String requestBody = """
                {
                    "query": "",
                    "region": "US"
                }
                """;

        mockMvc.perform(post("/api/v1/search")
                        .header("X-API-Key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingQuery() throws Exception {
        String requestBody = """
                {
                    "region": "US"
                }
                """;

        mockMvc.perform(post("/api/v1/search")
                        .header("X-API-Key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAllowHealthEndpointWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void shouldAuthenticateAndGetApiKey() throws Exception {
        String authBody = """
                {
                    "username": "admin",
                    "password": "change-me-in-production"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apiKey").isString())
                .andExpect(jsonPath("$.message").value("API Key generated successfully"));
    }

    @Test
    void shouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        String authBody = """
                {
                    "username": "admin",
                    "password": "wrongpassword"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authBody))
                .andExpect(status().isUnauthorized());
    }
}
