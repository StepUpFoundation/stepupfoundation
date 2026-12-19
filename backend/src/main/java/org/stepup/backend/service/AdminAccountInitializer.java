package org.stepup.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.stepup.backend.persistence.AdminUser;
import org.stepup.backend.persistence.AdminUserRepository;

@Component
public class AdminAccountInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String initialUsername;
    private final String initialPassword;

    public AdminAccountInitializer(
        AdminUserRepository adminUserRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.admin.initial-username}") String initialUsername,
        @Value("${app.admin.initial-password}") String initialPassword
    ) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialUsername = initialUsername;
        this.initialPassword = initialPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (adminUserRepository.count() > 0) {
            return;
        }

        if (initialPassword == null || initialPassword.isBlank()) {
            LOGGER.warn("No admin account was created. Set ADMIN_INITIAL_PASSWORD before the first startup.");
            return;
        }

        adminUserRepository.save(new AdminUser(initialUsername, passwordEncoder.encode(initialPassword)));
        LOGGER.info("Created initial admin account for username={}", initialUsername);
    }
}
