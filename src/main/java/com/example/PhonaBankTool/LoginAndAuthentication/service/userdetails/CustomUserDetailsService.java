package com.example.PhonaBankTool.LoginAndAuthentication.service.userdetails;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import com.example.PhonaBankTool.UserAccess.UserManagement.repository.UserRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepo userRepo;
    private final TitleService titleService;

    public CustomUserDetailsService(UserRepo userRepo, TitleService titleService) {
        this.userRepo = userRepo;
        this.titleService = titleService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        log.debug("Loading user details for username: {}", username);

        // Find user by userId (sAMAccountName)
        User user = userRepo.findByUserId(username)
                .orElseThrow(() -> {
                    log.error("User not found: {}", username);
                    return new UsernameNotFoundException("User not found: " + username);
                });


        Set<GrantedAuthority> authorities = buildAuthorities(user);
        log.debug("User {} loaded with {} authorities", username, authorities.size());

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUserId())
                .password("") // No password stored locally - LDAP handles authentication
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.getActive())
                .build();
    }


    private Set<GrantedAuthority> buildAuthorities(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // Super Admin gets all permissions
        if (Boolean.TRUE.equals(user.getSuperAdmin())) {
            log.debug("User {} is a Super Admin", user.getUserId());
            authorities.add(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
            return authorities;
        }

        // Regular users get permissions from their title
        Long titleId = user.getTitle().getId();

        TitleDTO titleDTO = titleService.findById(titleId);
        RoleDTO role = titleDTO.getRole();
        if (role == null) {
            log.debug("No roles defined for title: {}", titleDTO.getTitleName());
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        } else {
            String authority = role.getCode();
            // Ensure role has ROLE_ prefix
            if (!authority.startsWith("ROLE_")) {
                authority = "ROLE_" + authority;
            }
            authorities.add(new SimpleGrantedAuthority(authority));
            log.debug("Added authority {} for user {}", authority, user.getUserId());

        }

        return authorities;
    }
}