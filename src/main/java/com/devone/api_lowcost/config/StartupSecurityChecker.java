package com.devone.api_lowcost.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StartupSecurityChecker {

    private static final Logger log = LoggerFactory.getLogger(StartupSecurityChecker.class);

    private final String adminUsername;
    private final String adminPassword;

    public StartupSecurityChecker(
            @Value("${api-lowcost.security.admin-username:admin}") String adminUsername,
            @Value("${api-lowcost.security.admin-password:change-me-in-production}") String adminPassword
    ) {
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @PostConstruct
    void checkDefaults() {
        if ("change-me-in-production".equals(adminPassword)) {
            log.warn("╔══════════════════════════════════════════════════════════════╗");
            log.warn("║  SECURITY WARNING: Using default admin password!           ║");
            log.warn("║  Set ADMIN_USERNAME and ADMIN_PASSWORD env vars in prod.   ║");
            log.warn("╚══════════════════════════════════════════════════════════════╝");
        }
        if ("admin".equals(adminUsername) && "change-me-in-production".equals(adminPassword)) {
            log.warn("╔══════════════════════════════════════════════════════════════╗");
            log.warn("║  Using default admin credentials. NOT SAFE FOR PRODUCTION. ║");
            log.warn("╚══════════════════════════════════════════════════════════════╝");
        }
    }
}
