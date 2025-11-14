package com.se.hub.application.projectmanagementservice.profilemanagement.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FtesProfileResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.FtesUserInfoResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.FtesProfileService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FtesProfileServiceImpl implements FtesProfileService {

    final WebClient webClient;
    final String ftesApiBaseUrl;

    public FtesProfileServiceImpl(@Value("${ftes.api.base-url:https://api.ftes.vn}") String ftesApiBaseUrl) {
        this.ftesApiBaseUrl = ftesApiBaseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(ftesApiBaseUrl)
                .build();
        log.info("FTES API base URL configured: {}", ftesApiBaseUrl);
    }

    @Override
    public FtesProfileResponse getProfileFromFtes(String userId, String authToken) {
        log.debug("Fetching profile from FTES for userId: {}", userId);
        
        try {
            // FTES API returns ApiResponse<ProfileResponse> wrapper
            ApiResponseWrapper responseWrapper = webClient.get()
                    .uri(ftesApiBaseUrl + "/api/profiles/view/{userId}", userId)
                    .header(HttpHeaders.AUTHORIZATION, authToken)
                    .retrieve()
                    .bodyToMono(ApiResponseWrapper.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            
            if (responseWrapper == null || responseWrapper.getResult() == null) {
                log.warn("FTES API returned null response for userId: {}", userId);
                throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found in FTES system");
            }
            
            log.debug("Successfully fetched profile from FTES for userId: {}", userId);
            return responseWrapper.getResult();
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Profile not found in FTES system for userId: {}", userId);
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "Profile not found in FTES system");
        } catch (WebClientResponseException e) {
            log.error("Error calling FTES API for userId: {}, status: {}, message: {}", 
                    userId, e.getStatusCode(), e.getMessage());
            throw new AppException(MessageCodeConstant.M008_BAD_REQUEST, 
                    "Failed to fetch profile from FTES system: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error calling FTES API for userId: {}", userId, e);
            throw new AppException(MessageCodeConstant.M008_BAD_REQUEST, 
                    "Failed to fetch profile from FTES system: " + e.getMessage());
        }
    }
    
    @Override
    public FtesUserInfoResponse getUserInfoFromFtes(String authToken) {
        log.debug("Fetching user info from FTES");
        
        try {
            // FTES API returns ApiResponse<UserInfoResponse> wrapper
            UserInfoApiResponseWrapper responseWrapper = webClient.get()
                    .uri(ftesApiBaseUrl + "/api/users/my-info")
                    .header(HttpHeaders.AUTHORIZATION, authToken)
                    .header(HttpHeaders.ACCEPT, "application/json")
                    .retrieve()
                    .bodyToMono(UserInfoApiResponseWrapper.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            
            if (responseWrapper == null || responseWrapper.getResult() == null) {
                log.warn("FTES API returned null response for user info");
                throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "User info not found in FTES system");
            }
            
            log.debug("Successfully fetched user info from FTES");
            return responseWrapper.getResult();
        } catch (WebClientResponseException.NotFound e) {
            log.warn("User info not found in FTES system");
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, "User info not found in FTES system");
        } catch (WebClientResponseException e) {
            log.error("Error calling FTES API for user info, status: {}, message: {}", 
                    e.getStatusCode(), e.getMessage());
            throw new AppException(MessageCodeConstant.M008_BAD_REQUEST, 
                    "Failed to fetch user info from FTES system: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error calling FTES API for user info", e);
            throw new AppException(MessageCodeConstant.M008_BAD_REQUEST, 
                    "Failed to fetch user info from FTES system: " + e.getMessage());
        }
    }
    
    /**
     * Wrapper for FTES ApiResponse
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ApiResponseWrapper {
        FtesProfileResponse result;
    }
    
    /**
     * Wrapper for FTES UserInfo ApiResponse
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class UserInfoApiResponseWrapper {
        FtesUserInfoResponse result;
    }
}

