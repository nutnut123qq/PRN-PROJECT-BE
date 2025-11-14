package com.se.hub.application.projectmanagementservice.configuration.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Service
public class FtesTokenService {
    
    @Value("${ftes.jwt.secret}")
    private String ftesSecretString;
    
    /**
     * Get FTES signing key for HS512 algorithm.
     * FTES system uses HS512 (HMAC-SHA-512) and signerKey.getBytes() directly without hashing.
     * 
     * IMPORTANT: To match FTES system behavior, we use the key directly without hashing.
     * If the key is shorter than 32 bytes, we pad it by repeating to meet minimum requirement.
     * This ensures signature validation matches FTES system.
     */
    private SecretKey getFtesSigningKey() {
        byte[] keyBytes = ftesSecretString.getBytes(StandardCharsets.UTF_8);
        
        // FTES system uses signerKey.getBytes() directly, so we should too
        // However, library requires minimum 32 bytes (256 bits)
        // If key is shorter, pad it by repeating (not hashing) to preserve compatibility
        if (keyBytes.length < 32) {
            // Pad key by repeating it until we have at least 32 bytes
            // This preserves the original key pattern while meeting library requirements
            byte[] paddedKey = new byte[32];
            for (int i = 0; i < 32; i++) {
                paddedKey[i] = keyBytes[i % keyBytes.length];
            }
            keyBytes = paddedKey;
            log.debug("Secret key was shorter than 32 bytes, padded by repeating to 32 bytes to match FTES behavior");
        }
        
        // Try to create key directly - if it fails due to weak key, we'll catch and handle
        try {
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (io.jsonwebtoken.security.WeakKeyException e) {
            // If key is still too weak even after padding, log warning but try to proceed
            // This might happen if the original key is very short
            log.warn("Key might be too weak, but attempting to use it to match FTES system behavior: {}", e.getMessage());
            // Try with minimum required length
            if (keyBytes.length < 32) {
                byte[] minKey = new byte[32];
                System.arraycopy(keyBytes, 0, minKey, 0, Math.min(keyBytes.length, 32));
                // Fill remaining with key repetition
                for (int i = keyBytes.length; i < 32; i++) {
                    minKey[i] = keyBytes[i % keyBytes.length];
                }
                keyBytes = minKey;
            }
            return Keys.hmacShaKeyFor(keyBytes);
        }
    }
    
    /**
     * Giải mã token từ FTES để lấy thông tin user
     * FTES system uses HS512 algorithm
     */
    public Claims decodeFtesToken(String ftesToken) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getFtesSigningKey())
                    .build()
                    .parseClaimsJws(ftesToken)
                    .getBody();
        } catch (Exception e) {
            log.error("Failed to decode FTES token. Error: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Lấy user ID từ FTES token
     * FTES token có thể chứa user ID trong subject hoặc trong claims
     */
    public String extractUserIdFromFtesToken(String ftesToken) {
        try {
            Claims claims = decodeFtesToken(ftesToken);
            // Thử lấy từ claim "userId" hoặc "id" trước, nếu không có thì dùng subject
            String userId = (String) claims.get("userId");
            if (userId == null) {
                userId = (String) claims.get("id");
            }
            if (userId == null) {
                userId = claims.getSubject();
            }
            return userId;
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract user ID from FTES token", e);
        }
    }
    
    /**
     * Validate FTES token
     */
    public boolean validateFtesToken(String ftesToken) {
        try {
            Claims claims = decodeFtesToken(ftesToken);
            boolean expired = isTokenExpired(claims);
            if (expired) {
                log.warn("FTES token is expired. Expiration: {}, Current: {}", 
                    claims.getExpiration(), new Date());
            }
            return !expired;
        } catch (io.jsonwebtoken.security.SignatureException e) {
            log.error("FTES token signature validation failed: {}", e.getMessage());
            return false;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.warn("FTES token is expired: {}", e.getMessage());
            return false;
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            log.error("FTES token is malformed: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("FTES token validation failed with unexpected error: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Kiểm tra token có hết hạn không
     */
    private boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(new Date());
    }
    
    /**
     * Kiểm tra FTES token có hết hạn không
     */
    public boolean isFtesTokenExpired(String ftesToken) {
        try {
            Claims claims = decodeFtesToken(ftesToken);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
