package com.devone.api_lowcost.domain.port;

import java.util.Optional;

public interface ApiKeyRepository {

    Optional<String> getKeyByUsername(String username);

    boolean isValidKey(String apiKey);

    String createKey(String username, String password);
}
