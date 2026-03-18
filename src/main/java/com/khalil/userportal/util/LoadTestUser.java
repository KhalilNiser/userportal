package com.khalil.userportal.util;


/**
 * =================================================================
 *                      IMPORTS/DEPENDENCIES
 * =================================================================
 */
import com.khalil.userportal.model.User;
import com.khalil.userportal.security.authz.AppRole;
import com.khalil.userportal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
@Profile( "!test" ) // Exclude this configuration from test profile
public class LoadTestUser
{
    /**
     * =================================================================
     *                     LOAD TEST USER
     * =================================================================
     * This method defines a "CommandLineRunner bean" that loads a
     * test user into the database when the application starts.
     *
     * It checks if a user with the username "testuser" already
     * exists. If not, it creates a new user with the specified
     * username, email, and password.
     * @param userRepository
     * @param passwordEncoder
     * @return CommandLineRunner
     */
    @Bean
    public CommandLineRunner loadTestUserRunner( UserRepository userRepository,
        PasswordEncoder passwordEncoder )
    {
        return args ->
        {
            final String username = "testuser";
            final String rawPassword = "testpassword123";

            User user = userRepository.findByUsername( username )
            .orElseGet( User::new );

            user.setUsername( username );
            user.setEmail( "testuser@example.com" );
            user.setPassword( passwordEncoder.encode( rawPassword ) );
            user.setRole( AppRole.USER );

            userRepository.save( user );

            System.out.println( "Ensured test user exists: "
            + username + " / " + rawPassword );
        };
    }
}
