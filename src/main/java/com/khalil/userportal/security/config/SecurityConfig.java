
package com.khalil.userportal.security.config;

/**
 * =================================================================
 * Author: Khalil
 * Date: 2026-03-12
 * Project: userportal
 *                      IMPORTS/DEPENDENCIES
 * =================================================================
 */
import com.khalil.userportal.security.CustomUserDetailsService;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
// CORS_IMPORTS
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;


/**
 * ================================================================
 *                          CLASS DESCRIPTION
 * ================================================================
 * The SecurityConfig class is responsible for configuring
 * the security settings of the application. It defines
 * multiple security filter chains to handle different types
 * of requests, such as those for the H2 console, web endpoints,
 * and API endpoints. The class also provides beans for password
 * encoding, authentication provider, and JWT decoding.
 * The security configurations ensure that the application is
 * protected against unauthorized access while allowing necessary
 * endpoints to be accessed without authentication, such as the H2
 * console and authentication endpoints. The use of JWT for API
 * security allows for stateless authentication, enhancing the
 * scalability and security of the application.
 */
@Configuration
public class SecurityConfig
{
    /**
     * The "CustomUserDetailsService" is injected into
     * the "SecurityConfig" class to allow it to be
     * used for authentication purposes.
     */
    private final CustomUserDetailsService userDetailsService;

    /**
     * =================================================================
     *                    CONSTRUCTOR
     * ================================================================
     * Constructor for "SecurityConfig" that takes a
     * "CustomUserDetailsService" as a parameter.
     * @param userDetailsService
     */
    public SecurityConfig( CustomUserDetailsService userDetailsService )
    {
        this.userDetailsService = userDetailsService;
    }


    /**
     * =================================================================
     *                     PASSWORD ENCODER BEAN
     * =================================================================
     * Defines a bean for password encoding using BCrypt.
     * This is used to securely hash user passwords before
     * storing them in the database.
     *
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }


    /**
     * =================================================================
     *                     AUTHENTICATION PROVIDER BEAN
     * =================================================================
     * Defines a bean for the authentication provider,
     * which uses the "CustomUserDetailsService" to load
     * user details and the "PasswordEncoder" to verify
     * passwords during authentication.
     *
     * @return DaoAuthenticationProvider
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider()
    {
        DaoAuthenticationProvider authProvider = new
        DaoAuthenticationProvider( userDetailsService );
        authProvider.setPasswordEncoder( passwordEncoder() );
        return authProvider;
    }


    /**
     * =================================================================
     *                      H2 CONSOLE FILTER CHAIN BEAN
     * =================================================================
     * This filter chain is specifically for the H2 Console, which is a
     * web-based database management tool. It disables CSRF protection,
     * frame options, request caching, and security context to allow
     * the H2 Console to function properly.
     *
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    @Order(0)
    public SecurityFilterChain h2Chain(
        HttpSecurity http )
        throws Exception
    {
        http.securityMatcher( "/h2-console/**" )
        .csrf( csrf -> csrf.disable() )
        .headers( headers -> headers.
            frameOptions( frame -> frame.disable() ) )
        .requestCache( cache -> cache.disable() )
        .securityContext( sctx -> sctx.disable() )
        .authorizeHttpRequests( auth -> auth
            .anyRequest().permitAll() );

        return http.build();
    }


    /**
     * =================================================================
     *                      WEB FILTER CHAIN BEAN
     * =================================================================
     * — Session based
     * — Form login (default Spring login page)
     * — Applies to /web/** plus /login, /logout, /error
     *
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    @Order(1)
    public SecurityFilterChain webChain(
        HttpSecurity http )
    throws Exception
    {
        http.securityMatcher( "/web/**", "/login",
        "/logout", "/error" )

        .authorizeHttpRequests( auth -> auth
            .requestMatchers( "/login", "/error" ).permitAll()
            .requestMatchers( "/logout" ).authenticated()
            .anyRequest().authenticated()
        )

        // Form login for browser/web paths
        .formLogin( form -> form.permitAll() )
        // Disable basic auth for web paths
        .httpBasic( basic -> basic.disable() );

        return http.build();
    }


    /**
     * ===============================================================
     *                     API FILTER CHAIN BEAN
     * ===============================================================
     * — Stateless (no sessions)
     * — JWT based authentication
     * — Applies to /api/** and /auth/**
     *
     * Note: /auth/** is included here to allow for token generation endpoints
     * to be accessed without authentication, while still applying JWT security to
     * the API endpoints.
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    @Order(2)
    public SecurityFilterChain apiChain( HttpSecurity http )
    throws Exception
    {
        /**
         * Match API and Auth endpoints for JWT security.
         */
        http
        .securityMatcher( "/api/**", "/auth/**" )
        .cors( cors -> cors.configurationSource(
            corsConfigurationSource() ) )
        .csrf( csrf -> csrf.disable() )
        .sessionManagement( session -> session
            .sessionCreationPolicy( SessionCreationPolicy.STATELESS ) )

        .authorizeHttpRequests( auth -> auth
            .requestMatchers( HttpMethod.OPTIONS, "/**" )
            .permitAll() // Allow CORS preflight requests
            .requestMatchers
            (
                "/auth/login",
                "/auth/register",
                "/auth/refresh"
            ).permitAll()
            .requestMatchers( "/api/secure/**" ).hasRole( "ADMIN" )
            .requestMatchers( "/api/**" ).authenticated()
            .anyRequest().denyAll()
        )

        .httpBasic( basic -> basic.disable() )
        .formLogin( form -> form.disable() )
        .oauth2ResourceServer( oauth2 -> oauth2.jwt( jwt -> {} ) );

        return http.build();
    }


    /**
     * ================================================================
     *                     CATCH-ALL FILTER CHAIN BEAN
     * ================================================================
     * This filter chain serves as a fallback for any
     * requests that do not match the previous chains.
     * It ensures that any unmatched requests are still
     * subject to security rules, while allowing certain
     * public endpoints to be accessed without authentication.
     *
     * @param http
     * @return
     * @throws Exception
     */
    @Bean
    @Order(3)
    public SecurityFilterChain catchAllChain(
        HttpSecurity http )
        throws Exception
    {
        /**
         * Match all requests that haven't been
         * matched by previous chains.
         */
        http
        .securityMatcher( "/**" )
        .cors( cors -> cors.configurationSource(
            corsConfigurationSource() ) )
        .csrf( csrf -> csrf.disable() )

        .authorizeHttpRequests( auth -> auth
            .requestMatchers( "/secure/**").authenticated()
            .requestMatchers(
            "/favicon.ico",
            "/ping",
            "/static/**",
            "/css/**",
            "/js/**",
            "/images/**",
            "/webjars/**" )
            .permitAll().anyRequest().authenticated()
        )

        /**
        * Default behavior for "random stray" endpoints:
        * Redirect to login in browser
        */
        .formLogin( form -> form.permitAll() )
        /**
        * Do not allow basic on random endpoints
         * (API Basic stays in appChain)
         */
        .httpBasic( basic -> basic.disable() );

        return http.build();
    }


    /**
     * ================================================================
     *                      JWT DECODER BEAN
     * ================================================================
     * Defines a bean for decoding JWT tokens. It uses the
     * secret key specified in the application properties
     * to create a secret key.
     */
    @Bean
    public JwtDecoder jwtDecoder(
        @Value( "${jwt.secret}" ) String secret )
    {
        byte[] keyBytes = secret.getBytes( StandardCharsets.UTF_8 );
        SecretKeySpec secretKey = new SecretKeySpec( keyBytes, "HmacSHA256" );
        return NimbusJwtDecoder.withSecretKey( secretKey ).build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource()
    {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins( List.of(
            "http://localhost:5173",
            "http://127.0.0.1:4173"
        ) );
        configuration.setAllowedMethods( List.of(
            "GET", "POST", "PUT", "DELETE", "OPTIONS" ) );

        configuration.setAllowedHeaders( List.of( "*" ) );
        configuration.setAllowCredentials( true );

        UrlBasedCorsConfigurationSource source = new
        UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration( "/**", configuration);

        return source;
    }

}
