package com.se.hub.application.projectmanagementservice.configuration.jwt;

import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // For backward compatibility, treat username as user ID
        return loadUserById(username);
    }
    
    /**
     * Load user by ID (user ID from FTES token)
     */
    public UserDetails loadUserById(String userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + userId));
        
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (user.getRole() != null) {
            String roleAuthority = "ROLE_" + user.getRole().getName();
            authorities.add(new SimpleGrantedAuthority(roleAuthority));
        }

        // Use user ID as username for UserDetails
        return new org.springframework.security.core.userdetails.User(
                user.getId(),
                "",
                user.getStatus().toString().equals("ACTIVE"),
                true,
                true,
                user.getStatus().toString().equals("ACTIVE"),
                authorities
        );
    }
}
