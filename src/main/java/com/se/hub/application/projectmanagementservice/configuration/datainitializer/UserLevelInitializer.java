package com.se.hub.application.projectmanagementservice.configuration.datainitializer;

import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserLevel;
import com.se.hub.application.projectmanagementservice.profilemanagement.enumration.Level;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.UserLevelRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserLevelInitializer {
    UserLevelRepository userLevelRepository;

    @Bean
    ApplicationRunner initializeUserLevels() {
        return args -> {
            log.info("Initializing user levels.....");
            initializeUserLevel(Level.COPPER.toString(), 0, 999);
            initializeUserLevel(Level.SILVER.toString(), 1000, 2999);
            initializeUserLevel(Level.GOLD.toString(), 3000, 5999);
            initializeUserLevel(Level.PLATINUM.toString(), 6000, 9999);
            initializeUserLevel(Level.DIAMOND.toString(), 10000, 999999);
            log.info("User level initialization completed .....");
        };
    }

    private void initializeUserLevel(String level, int minPoints, int maxPoints) {
        if (userLevelRepository.findByLevel(level).isEmpty()) {
            userLevelRepository.save(UserLevel.builder()
                    .level(level)
                    .minPoints(minPoints)
                    .maxPoints(maxPoints)
                    .build());
            log.info("User level {} has been created ({}~{} points)", level, minPoints, maxPoints);
        }
    }
}
