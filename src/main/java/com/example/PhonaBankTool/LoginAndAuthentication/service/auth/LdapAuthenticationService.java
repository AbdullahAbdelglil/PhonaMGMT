package com.example.PhonaBankTool.LoginAndAuthentication.service.auth;

import com.example.PhonaBankTool.LoginAndAuthentication.dto.LdapUserDTO;
import com.example.PhonaBankTool.LoginAndAuthentication.dto.request.LoginRequest;
import com.example.PhonaBankTool.LoginAndAuthentication.dto.response.LoginResponse;
import com.example.PhonaBankTool.LoginAndAuthentication.service.ldap.LdapUserService;
import com.example.PhonaBankTool.LoginAndAuthentication.service.jwt.JwtUtils;
import com.example.PhonaBankTool.LoginAndAuthentication.service.userdetails.CustomUserDetailsService;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.PhUserSession;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.PhUserSessionService;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LdapAuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(LdapAuthenticationService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final LdapUserService ldapUserService;
    private final TitleService titleService;
    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;
    private final PhUserSessionService phUserSessionService;

    public LdapAuthenticationService(
            AuthenticationManager authenticationManager,
            JwtUtils jwtUtils,
            LdapUserService ldapUserService,
            TitleService titleService,
            UserService userService,
            CustomUserDetailsService userDetailsService,
            PhUserSessionService phUserSessionService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.ldapUserService = ldapUserService;
        this.titleService = titleService;
        this.userService = userService;
        this.userDetailsService = userDetailsService;
        this.phUserSessionService = phUserSessionService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletResponse response) {
        log.debug("Login attempt initiated");

        // Step 1: Authenticate against LDAP/Active Directory first
        Authentication ldapAuth;
        try {
            ldapAuth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException ex) {
            log.warn("Authentication failed - invalid credentials");
            throw new BadCredentialsException("Authentication failed");
        }

        // Step 2: Retrieve LDAP user details
        LdapUserDTO adUser = ldapUserService.findUserByUsername(request.getUsername());
        if (adUser == null) {
            log.error("LDAP user details not retrievable");
            throw new UsernameNotFoundException("Authentication failed");
        }

        String phonaUserId = adUser.getsAMAccountName();

        // Step 3: Check for existing active session (with pessimistic lock to prevent race condition)
        if (phUserSessionService.hasActiveSession(phonaUserId)) {
            log.warn("Login blocked - active session exists");
            throw new AuthenticationException("Authentication failed") {};
        }

        // Step 4: Sync or validate user in local database
        Optional<UserDTO> phonaUserOpt = userService.findByUserId(phonaUserId);
        UserDTO userDTO;
        if (phonaUserOpt.isEmpty()) {
            log.info("First-time login detected, syncing user");
            userDTO = syncUserToLocalDatabase(adUser);
        } else {
            userDTO = phonaUserOpt.get();
            validateUserAccess(userDTO);
        }

        // Step 5: Load user details for authorities
        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(phonaUserId);
        } catch (UsernameNotFoundException ex) {
            log.error("User not found in local database after sync");
            throw new UsernameNotFoundException("Authentication failed");
        }

        // Step 6: Create session
        PhUserSession currentUserSession = phUserSessionService.createSessionForUser(userDTO);

        // Step 7: Generate JWT token
        String titleName = userDTO.getTitle().getTitleName();
        String token = jwtUtils.generateToken(
                phonaUserId,
                titleName,
                currentUserSession.getId(),
                userDetails.getAuthorities()
        );

        // Step 8: Set response header
        response.setHeader("Authorization", "Bearer " + token);

        // Step 9: Prepare response
        adUser.setTitle(titleName);
        adUser.setActions(userDTO.getTitle().getRole().getActions());
        adUser.setRole(userDTO.getTitle().getRole().getRoleName());

        log.info("Login completed successfully");

        return new LoginResponse(
                adUser,
                "Login successful",
                200,
                token
        );
    }

    protected UserDTO syncUserToLocalDatabase(LdapUserDTO adUser) {
        log.info("Syncing new user to local database");

        String adUserTitle = adUser.getTitle();

        if (adUserTitle == null || adUserTitle.trim().isEmpty()) {
            log.warn("User has no title assigned");
            throw new AuthorizationDeniedException("Authentication failed");
        }

        String titleCode = generateTitleCode(adUserTitle);
        if (!titleService.existsByCode(titleCode)) {
            log.warn("User title not found in system");
            throw new AuthorizationDeniedException("Authentication failed");
        }

        TitleDTO currentUserTitle = titleService.findByCode(titleCode);
        UserDTO createdUser = createNewUser(adUser, currentUserTitle);

        log.info("User successfully synced");
        return createdUser;
    }

    private String generateTitleCode(String titleName) {
        return titleName.replaceAll("\\s", "");
    }

    private UserDTO createNewUser(LdapUserDTO adUser, TitleDTO title) {
        UserDTO user = new UserDTO();
        user.setName(adUser.getDisplayName());
        user.setUserId(adUser.getsAMAccountName());
        user.setActive(true);
        user.setSuperAdmin(false);
        user.setDeleted(false);
        user.setTitle(title);

        UserDTO savedUser = userService.save(user);
        log.debug("Created new user with title: {}", title.getTitleName());
        return savedUser;
    }

    private void validateUserAccess(UserDTO userDTO) {
        if (userDTO.isDeleted() || !userDTO.isActive()) {
            log.warn("Access denied for inactive or deleted user");
            throw new AuthorizationDeniedException("Authentication failed");
        }

        if (userDTO.getTitle() == null) {
            log.error("User has no title assigned");
            throw new AuthorizationDeniedException("Authentication failed");
        }
    }


    @Transactional
    public void logout(HttpServletRequest request) {
        String token = extractToken(request);

        if (token == null) {
            log.warn("Logout attempt without token");
            throw new IllegalArgumentException("No token provided");
        }

        try {
            // Validate token before processing
            if (!jwtUtils.isTokenValid(token)) {
                throw new IllegalArgumentException("Invalid token");
            }

            // Extract session ID and deactivate session
            String sessionIdStr = jwtUtils.extractSessionIdFromToken(token);
            phUserSessionService.deactivateUserSession(sessionIdStr);

            // Blacklist token
            jwtUtils.blacklistToken(token);

            log.info("Logout completed successfully");
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage());
            throw new RuntimeException("Logout failed");
        }
    }

    private String extractToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }
}