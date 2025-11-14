package com.se.hub.application.projectmanagementservice.paymentmanagement.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.Deposit;
import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.DepositStatus;
import com.se.hub.application.projectmanagementservice.paymentmanagement.repository.DepositRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Profile;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.ProfileRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/webhook/payment")
@RequiredArgsConstructor
@Slf4j
public class DepositWebhookController {
    
    private final ObjectMapper objectMapper;
    private final DepositRepository depositRepository;
    private final ProfileRepository profileRepository;
    private static final String EXPECTED_SECURE_TOKEN = "sehub2025#secure*token";
    
    @PostMapping
    @Transactional
    public ResponseEntity<String> handleDepositWebhook(HttpServletRequest request) throws IOException {
        // Verify secure token
        String secureToken = request.getHeader("secure-token");
        if (secureToken == null || !secureToken.equals(EXPECTED_SECURE_TOKEN)) {
            log.warn("Unauthorized webhook attempt");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"success\":false,\"message\":\"Unauthorized\"}");
        }
        
        // Parse webhook payload
        JsonNode json = objectMapper.readTree(request.getInputStream());
        JsonNode transactions = json.get("data");
        
        if (transactions == null || !transactions.isArray()) {
            return ResponseEntity.badRequest().body("{\"success\":false,\"message\":\"Invalid payload\"}");
        }
        
        // Get recent pending deposits
        Pageable pageable = PageRequest.of(0, 20);
        List<Deposit> pendingDeposits = depositRepository.findByStatus(DepositStatus.PENDING, pageable).getContent();
        
        StringBuilder response = new StringBuilder("Processed: ");
        boolean hasMatch = false;
        
        // Process each transaction
        for (JsonNode transaction : transactions) {
            JsonNode amountNode = transaction.get("amount");
            JsonNode descNode = transaction.get("description");
            
            if (amountNode == null || descNode == null) {
                continue;
            }
            
            double amount = amountNode.asDouble();
            String transactionDesc = descNode.asText().toLowerCase().trim();
            
            // Match with pending deposits
            for (Deposit deposit : pendingDeposits) {
                String depositDesc = deposit.getDescription().toLowerCase().trim();
                
                if (transactionDesc.contains(depositDesc)) {
                    hasMatch = true;
                    
                    // Verify amount matches
                    if (Math.abs(amount - deposit.getAmount()) < 0.01) {
                        // Process successful deposit
                        deposit.setStatus(DepositStatus.SUCCESS);
                        deposit.setCompletedDate(LocalDateTime.now());
                        depositRepository.save(deposit);
                        
                        // Add points to user's stats
                        Profile profile = profileRepository.findByUserId(deposit.getUser().getId())
                                .orElseThrow(() -> new RuntimeException("Profile not found"));
                        
                        if (profile.getUserStats() != null) {
                            // Convert amount to points: 1 VND = 1 point
                            int pointsToAdd = (int) Math.floor(amount);
                            profile.getUserStats().setPoints(profile.getUserStats().getPoints() + pointsToAdd);
                            profileRepository.save(profile);
                        }
                        
                        log.info("Deposit completed: depositId={}, userId={}, amount={}", 
                                deposit.getId(), deposit.getUser().getId(), amount);
                        
                        response.append(depositDesc).append(" (SUCCESS), ");
                    } else {
                        // Amount mismatch
                        deposit.setStatus(DepositStatus.FAILED);
                        depositRepository.save(deposit);
                        
                        log.warn("Deposit amount mismatch: expected={}, actual={}", 
                                deposit.getAmount(), amount);
                        
                        response.append(depositDesc).append(" (FAILED - amount mismatch), ");
                    }
                    
                    break;
                }
            }
        }
        
        if (!hasMatch) {
            return ResponseEntity.ok("Received: no matches");
        } else {
            String result = response.substring(0, response.length() - 2);
            return ResponseEntity.ok(result);
        }
    }
}
