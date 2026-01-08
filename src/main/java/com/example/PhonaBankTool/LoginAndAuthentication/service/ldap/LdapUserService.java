package com.example.PhonaBankTool.LoginAndAuthentication.service.ldap;

import com.example.PhonaBankTool.LoginAndAuthentication.dto.LdapUserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.stereotype.Service;

import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import java.util.List;

@Service
public class LdapUserService {

    private static final Logger log = LoggerFactory.getLogger(LdapUserService.class);

    private final LdapTemplate ldapTemplate;

    @Value("${spring.ldap.search-base}")
    private String searchBase;

    public LdapUserService(LdapTemplate ldapTemplate) {
        this.ldapTemplate = ldapTemplate;
    }

    /**
     * Find user by username (sAMAccountName) in Active Directory
     * Uses parameterized query to prevent LDAP injection
     */
    public LdapUserDTO findUserByUsername(String username) {

        if (username == null || username.trim().isEmpty()) {
            log.warn("Attempted to search for user with null or empty username");
            return null;
        }

        // Sanitize username to prevent LDAP injection
        String sanitizedUsername = sanitizeUsername(username);

        log.debug("Searching for user: {} in base: {}", sanitizedUsername, searchBase);

        try {
            // Use LdapQueryBuilder for safe, parameterized queries
            List<LdapUserDTO> users = ldapTemplate.search(
                    LdapQueryBuilder
                            .query()
                            .base(searchBase)
                            .where("objectClass").is("user")
                            .and("sAMAccountName").is(sanitizedUsername),
                    (AttributesMapper<LdapUserDTO>) this::mapAttributes
            );

            if (users.isEmpty()) {
                log.warn("No user found with username: {}", sanitizedUsername);
                return null;
            }

            if (users.size() > 1) {
                log.warn("Multiple users found with username: {}, returning first", sanitizedUsername);
            }

            LdapUserDTO user = users.get(0);
            log.debug("User found: {}", user.getDisplayName());
            return user;

        } catch (Exception e) {
            log.error("Error searching for user {}: {}", sanitizedUsername, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Map LDAP attributes to LdapUserDTO
     */
    private LdapUserDTO mapAttributes(Attributes attrs) throws NamingException {
        LdapUserDTO user = new LdapUserDTO();

        user.setTitle(getAttributeValue(attrs, "title"));
        user.setUsername(getAttributeValue(attrs, "sAMAccountName"));
        user.setDisplayName(getAttributeValue(attrs, "displayName"));
        user.setsAMAccountName(getAttributeValue(attrs, "sAMAccountName"));
        user.setDepartment(getAttributeValue(attrs, "department"));
        log.debug("Mapped user: {}", user.getDisplayName());

        return user;
    }

    /**
     * Safely extract attribute value from LDAP attributes
     */
    private String getAttributeValue(Attributes attrs, String attrName) throws NamingException {
        if (attrs.get(attrName) != null) {
            Object value = attrs.get(attrName).get();
            return value != null ? value.toString() : null;
        }
        return null;
    }

    /**
     * Sanitize username to prevent LDAP injection attacks
     * Removes potentially dangerous characters
     */
    private String sanitizeUsername(String username) {
        if (username == null) {
            return "";
        }

        // Remove LDAP special characters to prevent injection
        // Allow only alphanumeric, dot, dash, underscore, and @ symbol
        return username.replaceAll("[^a-zA-Z0-9._@-]", "");
    }

    /**
     * Check if user exists in LDAP
     */
    public boolean userExists(String username) {
        return findUserByUsername(username) != null;
    }
}