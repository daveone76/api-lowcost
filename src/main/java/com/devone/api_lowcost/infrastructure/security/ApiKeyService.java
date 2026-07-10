package com.devone.api_lowcost.infrastructure.security;

import com.devone.api_lowcost.domain.port.ApiKeyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ApiKeyService implements ApiKeyRepository {

    private static final String KEY_PREFIX = "ak_";
    private static final int KEY_BYTES = 24;
    private static final int SALT_BYTES = 16;

    private final Map<String, StoredKey> keyStore = new ConcurrentHashMap<>();
    private final Map<String, StoredCredentials> credentials = new ConcurrentHashMap<>();

    public ApiKeyService(
            @Value("${api-lowcost.security.admin-username:admin}") String adminUsername,
            @Value("${api-lowcost.security.admin-password:admin123}") String adminPassword
    ) {
        StoredCredentials creds = hashPassword(adminPassword);
        credentials.put(adminUsername, creds);
        String apiKey = createKeyInternal(adminUsername);
        keyStore.put(apiKey, new StoredKey(adminUsername, true));
    }

    @Override
    public Optional<String> getKeyByUsername(String username) {
        return keyStore.entrySet().stream()
                .filter(e -> e.getValue().username.equals(username))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    @Override
    public boolean isValidKey(String apiKey) {
        if (apiKey == null || !apiKey.startsWith(KEY_PREFIX)) {
            return false;
        }
        StoredKey stored = keyStore.get(apiKey);
        return stored != null && stored.active;
    }

    @Override
    public String createKey(String username, String password) {
        StoredCredentials storedCreds = credentials.get(username);
        if (storedCreds == null) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        if (!verifyPassword(password, storedCreds)) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        String apiKey = createKeyInternal(username);
        keyStore.put(apiKey, new StoredKey(username, true));
        return apiKey;
    }

    private String createKeyInternal(String username) {
        SecureRandom random = new SecureRandom();
        byte[] keyBytes = new byte[KEY_BYTES];
        random.nextBytes(keyBytes);
        return KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);
    }

    private StoredCredentials hashPassword(String password) {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_BYTES];
            random.nextBytes(salt);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hash = md.digest(password.getBytes());

            return new StoredCredentials(salt, hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    private boolean verifyPassword(String password, StoredCredentials stored) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(stored.salt());
            byte[] hash = md.digest(password.getBytes());
            return MessageDigest.isEqual(hash, stored.hash());
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify password", e);
        }
    }

    private record StoredKey(String username, boolean active) {}
    private record StoredCredentials(byte[] salt, byte[] hash) {}
}
