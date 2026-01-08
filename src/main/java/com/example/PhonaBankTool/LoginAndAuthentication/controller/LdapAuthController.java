package com.example.PhonaBankTool.LoginAndAuthentication.controller;

import com.example.PhonaBankTool.LoginAndAuthentication.dto.request.LoginRequest;
import com.example.PhonaBankTool.LoginAndAuthentication.dto.response.LoginResponse;
import com.example.PhonaBankTool.LoginAndAuthentication.service.auth.LdapAuthenticationService;
import com.example.PhonaBankTool.Util.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LdapAuthController {

    private static final Logger log = LoggerFactory.getLogger(LdapAuthController.class);

    private final LdapAuthenticationService authService;

    public LdapAuthController(LdapAuthenticationService authService) {
        this.authService = authService;
    }

    /**
     * Login endpoint - authenticates user against LDAP and returns JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse httpResponse) {

        log.info("Login request received for user: {}", request.getUsername());

        try {
            LoginResponse response = authService.login(request, httpResponse);
            log.info("Login successful for user: {}", request.getUsername());
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            log.warn("Login failed for user {}: Invalid credentials", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ResponseUtil.createErrorResponse("Invalid username or password", 401));

        } catch (UsernameNotFoundException e) {
            log.error("Login failed for user {}: User not found", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ResponseUtil.createErrorResponse(e.getMessage(), 404));

        } catch (AuthorizationDeniedException e) {
            log.error("Login failed for user {}: User not allowed", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ResponseUtil.createErrorResponse(e.getMessage(), 401));

        } catch (AuthenticationException e) {
            log.error("Login failed for user {}: User already logged in", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ResponseUtil.createErrorResponse("Login failed, the user already has an active session", 409));

        } catch (Exception e) {
            log.error("Unexpected error during login for user: {}", request.getUsername(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseUtil.createErrorResponse("An error occurred during login. Please try again.", 500));
        }
    }

    /**
     * Logout endpoint - blacklists the current JWT token
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        try {
            authService.logout(request);
            log.info("User logged out successfully");
            return ResponseEntity.ok(ResponseUtil.createSuccessResponse("Logged out successfully"));

        } catch (IllegalArgumentException e) {
            log.error("Error during logout", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.createErrorResponse(e.getMessage(), 400));
        } catch (Exception e) {
            log.error("Error during logout", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseUtil.createErrorResponse("Logout failed", 500));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Authentication Service",
                "timestamp", System.currentTimeMillis()
        ));
    }


}