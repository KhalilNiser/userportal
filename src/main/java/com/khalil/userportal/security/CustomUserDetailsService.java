package com.khalil.userportal.security;


/**
 * =================================================================
 * Author: Khalil
 * Date: 2026-03-18
 * Project: userportal
 *                      IMPORTS/DEPENDENCIES
 * =================================================================
 */
import com.khalil.userportal.model.User;
import com.khalil.userportal.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import java.util.List;


/**
 * =================================================================
 *                          CUSTOM USER DETAILS SERVICE
 * =================================================================
 * This service implements Spring Security's "UserDetailsService"
 * interface to provide user details for authentication. It
 * retrieves user information from the database using the
 * "UserRepository" and maps it to Spring Security's "UserDetails"
 * object.
 */
@Service
public class CustomUserDetailsService
    implements UserDetailsService
{

    /**
     * The `UserRepository` is injected into the
     * `CustomUserDetailsService` to allow it to
     * access user data from the database.
     */
    private final UserRepository userRepository;


    /**
     * =============================================================
     *                          CONSTRUCTORS
     * =============================================================
     * This constructor is used for dependency injection.
     * Constructor for "CustomUserDetailsService"
     * that takes a "UserRepository" as a parameter.
     */
    public CustomUserDetailsService( UserRepository userRepository )
    {
        this.userRepository = userRepository;
    }


    /**
     * =============================================================
     *                          LOAD USER BY USERNAME
     * =============================================================
     * This method retrieves a user from the database based
     * on the provided username. If the user is found, it
     * converts the user entity into a Spring Security
     * "UserDetails" object, which includes the username,
     * password, and authorities (roles/permissions). If the
     * user is not found, it throws a "UsernameNotFoundException".
     */
    @Override
    public UserDetails loadUserByUsername( String username )
    throws UsernameNotFoundException
    {
        User user = userRepository.findByUsername( username )
            .orElseThrow( () -> new
            UsernameNotFoundException( "User not found: " + username ) );

        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            List.of( new SimpleGrantedAuthority
                ( "ROLE_" + user.getRole().name() ) )
        );
    }

}
