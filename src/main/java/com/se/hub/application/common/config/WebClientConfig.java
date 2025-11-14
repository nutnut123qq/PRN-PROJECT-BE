package com.se.hub.application.common.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import io.netty.resolver.DefaultAddressResolverGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
public class WebClientConfig {
    
    @Bean
    public WebClient webClient() {
        // Cấu hình DNS timeout qua system property (nếu chưa được set)
        String dnsTimeout = System.getProperty("io.netty.resolver.dns.queryTimeoutMillis");
        if (dnsTimeout == null || dnsTimeout.isEmpty()) {
            System.setProperty("io.netty.resolver.dns.queryTimeoutMillis", "15000");
            log.info("Set DNS query timeout to 15 seconds via system property");
        }
        
        HttpClient httpClient = HttpClient.create(ConnectionProvider.builder("webclient-pool")
                .maxConnections(500)
                .pendingAcquireMaxCount(-1)
                .maxIdleTime(Duration.ofSeconds(20))
                .maxLifeTime(Duration.ofSeconds(60))
                .evictInBackground(Duration.ofSeconds(120))
                .build())
            .resolver(DefaultAddressResolverGroup.INSTANCE)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 15000) // Tăng connect timeout
            .option(ChannelOption.SO_KEEPALIVE, true)
            .responseTimeout(Duration.ofSeconds(30))
            .doOnConnected(connection ->
                connection.addHandlerLast(new ReadTimeoutHandler(30, TimeUnit.SECONDS))
                    .addHandlerLast(new WriteTimeoutHandler(30, TimeUnit.SECONDS))
            );
        
        log.info("WebClient configured with increased timeouts (connect: 15s, response: 30s, DNS: 15s)");
        log.info("If DNS issues persist, check: 1) System DNS server (10.10.0.2:53) accessibility, 2) Firewall rules, 3) Network connectivity");
        
        return WebClient.builder()
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }
}
