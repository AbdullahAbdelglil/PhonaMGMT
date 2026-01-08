package com.example.PhonaBankTool.Config;

import com.example.PhonaBankTool.LoginAndAuthentication.service.jwt.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.ldap.authentication.BindAuthenticator;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;
import org.springframework.security.ldap.search.FilterBasedLdapUserSearch;
import org.springframework.security.ldap.userdetails.LdapAuthoritiesPopulator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${spring.ldap.urls}")
    private String ldapUrls;

    @Value("${spring.ldap.username}")
    private String ldapBindUserName;

    @Value("${spring.ldap.password}")
    private String ldapBindPassword;

    @Value("${spring.ldap.userDnPattern}")
    private String userDnPattern;


    @Value("${spring.ldap.search-base}")
    private String searchBase;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        // Public endpoints
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/health",
                                "/api/roles/**",
                                "/api/titles/**",
                                "/actuator/health",
                                "/actuator/info",
                                "/error",
                                "/hello"
                        ).permitAll()
                        .requestMatchers("/api/users/**",
                                "/api/titles/**",
                                "/api/roles/**",
                                "/api/actions/**").hasAnyRole("SUPER_ADMIN", "USER_ACCESS_MAKER", "USER_ACCESS_CHECKER", "QA")
                        .requestMatchers("/api/super-admin/**").hasAnyRole("SUPER_ADMIN", "QA")
                        .requestMatchers("/api/maker-admin/**").hasAnyRole("SUPER_ADMIN", "USER_ACCESS_MAKER", "QA")
                        .requestMatchers("/api/checker-admin/**").hasAnyRole("SUPER_ADMIN", "USER_ACCESS_CHECKER", "QA")
                        .requestMatchers("/api/digital-maker/**").hasAnyRole("SUPER_ADMIN", "DIGITAL_OPS_MAKER", "QA")
                        .requestMatchers("/api/digital-checker/**").hasAnyRole("SUPER_ADMIN", "DIGITAL_OPS_CHECKER", "QA")
                        .requestMatchers("/api/subscriptions/**").hasAnyRole("SUPER_ADMIN", "DIGITAL_OPS_MAKER", "DIGITAL_OPS_CHECKER", "QA")

                        .anyRequest().authenticated()
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .cors(Customizer.withDefaults())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.addAllowedOriginPattern("*");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /**
     * ldapTemplate: Provides a high-level API to interact with your LDAP server (Active Directory).
     * Instead of writing raw LDAP code, you use LdapTemplate to:
     * Search
     * Authenticate
     * Bind / Unbind
     * Modify / Update entries
     * So basically, it’s your helper/service class for working with LDAP in Spring.
     * */
    @Bean
    public LdapTemplate ldapTemplate()  {
        return new LdapTemplate(contextSource());
    }

    @Bean
    public LdapContextSource contextSource()  {
        LdapContextSource contextSource = new LdapContextSource();
        contextSource.setUrl(ldapUrls);
        contextSource.setUserDn(ldapBindUserName); // admin-user DN (Service-account DN)
        contextSource.setPassword(ldapBindPassword); //(Service account password)
        contextSource.setBase("DC=nsgbeg,DC=local");
        return contextSource;
    }

    /**
     * userDnPattern: depends on how the organization treats his users
     * maybe it uses {uid} instead of {cn}, or the OUs hierarchy is different
     * */
    @Bean
    public AuthenticationManager authenticationManager(
            BaseLdapPathContextSource contextSource,
            LdapAuthoritiesPopulator authoritiesPopulator) {

        BindAuthenticator authenticator = new BindAuthenticator(contextSource);
        authenticator.setUserSearch(new FilterBasedLdapUserSearch(
                searchBase, "(sAMAccountName={0})", contextSource));
        authenticator.setUserAttributes(new String[]{
                "displayName", "mail", "userPrincipalName", "sAMAccountName"
        });
        return new ProviderManager(
                new LdapAuthenticationProvider(authenticator, authoritiesPopulator));
    }

    @Bean
    public LdapAuthoritiesPopulator authoritiesPopulator(LdapTemplate ldapTemplate) {
        return (dirContextOperations, username) -> {
            List<GrantedAuthority> authorities = new ArrayList<>();

            // get "memberOf" attributes of user
            String[] groups = dirContextOperations.getStringAttributes("memberOf");
            if (groups != null) {
                for (String dn : groups) {
                    if (dn != null && dn.startsWith("CN=")) {
                        String groupName = dn.split(",")[0].substring(3);
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + groupName.toUpperCase()));
                    }
                }
            }

            return authorities;
        };
    }
}
