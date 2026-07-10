package com.devone.api_lowcost.controller;

import com.devone.api_lowcost.dto.request.AuthRequest;
import com.devone.api_lowcost.dto.response.ApiKeyResponse;
import com.devone.api_lowcost.infrastructure.security.ApiKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "API Key management endpoints")
public class AuthController {

    private final ApiKeyService apiKeyService;

    public AuthController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping("/api-key")
    @Operation(summary = "Get an API Key", description = "Authenticate with username/password to receive an API Key")
    @ApiResponse(responseCode = "200", description = "API Key generated successfully",
            content = @Content(schema = @Schema(implementation = ApiKeyResponse.class)))
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public ResponseEntity<ApiKeyResponse> getApiKey(@Valid @RequestBody AuthRequest request) {
        try {
            String apiKey = apiKeyService.createKey(request.getUsername(), request.getPassword());
            ApiKeyResponse response = new ApiKeyResponse();
            response.setApiKey(apiKey);
            response.setUsername(request.getUsername());
            response.setMessage("API Key generated successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            ApiKeyResponse response = new ApiKeyResponse();
            response.setMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }
}
