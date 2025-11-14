package com.se.hub.application.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration for the application.
 * Uses Caffeine for in-memory caching with virtual thread support.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String ACHIEVEMENTS_CACHE = "achievements";
    public static final String USER_LEVELS_CACHE = "userLevels";
    public static final String FOLLOW_STATS_CACHE = "followStats";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                ACHIEVEMENTS_CACHE,
                USER_LEVELS_CACHE,
                FOLLOW_STATS_CACHE
        );
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .expireAfterAccess(10, TimeUnit.MINUTES)
                .recordStats());
        
        return cacheManager;
    }
}

