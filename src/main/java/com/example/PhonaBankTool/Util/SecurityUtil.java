package com.example.PhonaBankTool.Util;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SecurityUtil {

    private static final Logger log = LoggerFactory.getLogger(SecurityUtil.class);

    private final UserService userService;

    public SecurityUtil(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get the currently authenticated user's details
     *
     * @return UserDTO of the authenticated user
     * @throws UsernameNotFoundException if no user is authenticated or user not found in database
     */
    public UserDTO getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            log.warn("No authenticated user found in security context");
            throw new UsernameNotFoundException("No authenticated user found");
        }

        String username = auth.getName();

        if (username == null || "anonymousUser".equals(username)) {
            log.warn("Anonymous user attempted to access secured resource");
            throw new UsernameNotFoundException("Anonymous user not allowed");
        }

        log.debug("Retrieving user details for: {}", username);

        return userService.findByUserId(username)
                .orElseThrow(() -> {
                    log.error("Authenticated user not found in database: {}", username);
                    return new UsernameNotFoundException("User not found in database: " + username);
                });
    }

    /**
     * Get the username of the currently authenticated user
     *
     * @return username (userId) or null if not authenticated
     */
    public String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }

        return null;
    }

    /**
     * Check if the current user has the access right to take this action
     * */
    public void checkActionAuthority(String actionCode) {
        UserDTO currentUser = getCurrentUserDetails();
        if(currentUser.isSuperAdmin() || isTester()) return;

        Set<String> currentUserAllowedActions = getCurrentUserAllowedActions(currentUser);
        if((currentUserAllowedActions.isEmpty()||!currentUserAllowedActions.contains(actionCode))) {
            throw new AuthorizationDeniedException("Action Not Allowed");
        }
    }

    public boolean isTester() {
        UserDTO currentUser = getCurrentUserDetails();
        return currentUser.getTitle().getRole().getCode().equals("ROLE_QA");
    }

    public Set<String> getCurrentUserAllowedActions(UserDTO currentUser) {
        RoleDTO roleDTO = new RoleDTO();
        if(currentUser.getTitle()==null) {
            return new HashSet<>();
        }
        roleDTO = currentUser.getTitle().getRole();
        return roleDTO.getActions()
                .stream().map(ActionDTO::getCode)
                .collect(Collectors.toSet());
    }

    public boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        String roleToCheck = role.startsWith("ROLE_") ? role : "ROLE_" + role;

        return auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(roleToCheck));
    }

    public boolean isSuperAdmin() {
        return hasRole("SUPER_ADMIN");
    }
}