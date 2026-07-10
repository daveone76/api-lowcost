package com.devone.api_lowcost.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "API Key response")
public class ApiKeyResponse {

    @Schema(description = "Generated API Key", example = "ak_abc123def456")
    private String apiKey;

    @Schema(description = "Associated username", example = "admin")
    private String username;

    @Schema(description = "Success message", example = "API Key generated successfully")
    private String message;

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
