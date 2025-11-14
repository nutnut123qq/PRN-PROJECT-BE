package com.se.hub.application.projectmanagementservice.configuration.datainitializer;

import com.se.hub.application.projectmanagementservice.usermanagement.constant.StartDefinedRole;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.Role;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.enumration.UserStatus;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.RoleRepository;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitializer {

    @NonFinal
    @Value("${admin.username}")
    String adminUsername;

    @Bean
    @ConditionalOnProperty(
            prefix = "spring",
            value = "datasource.driverClassName",
            havingValue = "org.postgresql.Driver")
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
        log.info("Initializing application.....");
        return args -> {
            if (roleRepository.findByName(StartDefinedRole.ADMIN).isEmpty()) {
                roleRepository.save(Role.builder()
                        .name(StartDefinedRole.ADMIN)
                        .build());
                log.info("Admin role has been created");
            }
            // Admin user will be created automatically when they first login with FTES token
            // No need to create admin user here since we don't have email/password anymore
            log.info("Admin user will be created automatically on first FTES token login");
            log.warn("Note: Admin user authentication is now handled by FTES system");
            log.info("Application initialization completed .....");
        };
    }
}