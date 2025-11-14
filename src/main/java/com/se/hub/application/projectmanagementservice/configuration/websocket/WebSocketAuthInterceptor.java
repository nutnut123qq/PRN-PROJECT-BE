package com.se.hub.application.projectmanagementservice.configuration.websocket;

import com.se.hub.application.projectmanagementservice.configuration.jwt.FtesTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final FtesTokenService ftesTokenService;
    private final UserDetailsService userDetailsService;
    private final WebSocketSessionManager sessionManager;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            StompCommand command = accessor.getCommand();
            
            // Handle CONNECT - authenticate and register session
            if (StompCommand.CONNECT.equals(command)) {
                String token = accessor.getFirstNativeHeader("Authorization");
                
                log.debug("WebSocket CONNECT attempt with token: {}", token != null ? "present" : "missing");

                if (token != null && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                    
                    try {
                        if (ftesTokenService.validateFtesToken(token)) {
                            String userId = ftesTokenService.extractUserIdFromFtesToken(token);
                            UserDetails userDetails = userDetailsService.loadUserByUsername(userId);
                            
                            UsernamePasswordAuthenticationToken authentication = 
                                new UsernamePasswordAuthenticationToken(
                                    userDetails, 
                                    null, 
                                    userDetails.getAuthorities()
                                );
                            
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                            accessor.setUser(authentication);
                            
                            // Register session for this user
                            String sessionId = accessor.getSessionId();
                            if (sessionId != null) {
                                sessionManager.addSession(userId, sessionId);
                                log.info("✅ WebSocket authenticated: userId={}, sessionId={}", 
                                    userId, sessionId);
                            }
                        } else {
                            log.warn("Invalid FTES token for WebSocket connection");
                        }
                    } catch (Exception e) {
                        log.error("Error authenticating WebSocket connection: {}", e.getMessage());
                    }
                } else {
                    log.warn("No Authorization header found in WebSocket CONNECT");
                }
            }
            
            // Handle DISCONNECT - unregister session
            else if (StompCommand.DISCONNECT.equals(command)) {
                String sessionId = accessor.getSessionId();
                if (sessionId != null) {
                    sessionManager.removeSession(sessionId);
                    log.info("🔌 WebSocket disconnected: sessionId={}", sessionId);
                }
            }
        }

        return message;
    }
}
