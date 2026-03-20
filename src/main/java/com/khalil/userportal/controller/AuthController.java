package com.khalil.userportal.controller;


/**
 * ============================================================
 * Author: Khalil
 * Date: 2026-03-07
 * Project: userportal
 *                          IMPORTS/DEPENDENCIES
 * ============================================================
 */
import com.khalil.userportal.model.User;
import com.khalil.userportal.model.RefreshToken;
import com.khalil.userportal.dto.LoginRequest;
import com.khalil.userportal.dto.RegisterRequest;
import com.khalil.userportal.dto.AuthResponse;
import com.khalil.userportal.dto.ErrorResponse;
import com.khalil.userportal.dto.RefreshRequest;
import com.khalil.userportal.dto.RefreshResponse;
import com.khalil.userportal.dto.MessageResponse;
import com.khalil.userportal.repository.UserRepository;
import com.khalil.userportal.security.jwt.JwtUtil;
import com.khalil.userportal.security.authz.AppRole;
import com.khalil.userportal.service.RefreshTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Optional;


/**
 * =============================================================
 *                          CLASS DESCRIPTION
 * =============================================================
 * The AuthController class handles user authentication and
 * registration requests. It provides endpoints for user
 * login, registration, and token refresh operations. The
 * controller interacts with the UserRepository to manage
 * user data in the database. It also uses the PasswordEncoder
 * to securely hash user passwords and the JwtUtil to generate
 * JWT tokens for authenticated users.
 * The RefreshTokenService is used to issue and validate refresh
 * tokens, allowing users to maintain their authenticated sessions
 * without needing to login again frequently. The controller
 * returns appropriate HTTP status codes and responses based on the
 * success or failure of the authentication operations, ensuring a
 * secure and user-friendly experience for clients interacting with
 * the authentication API.
 */
@CrossOrigin( origins = {
    "http://localhost:5173",
    "http://127.0.0.1:4173"
} )
@RestController
@RequestMapping("/auth")
public class AuthController
{
    // PRIVATE CONSTANT VARIABLES
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;


    /**
     * ============================================================
     *                          CONSTRUCTOR
     * ============================================================
     * @param userRepository
     * @param passwordEncoder
     */
    public AuthController( UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtUtil jwtUtil,
        RefreshTokenService refreshTokenService )
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
    }


    /**
     *==============================================================
     *                          REGISTER ENDPOINT
     * ==============================================================
     * This endpoint allows new users to register by providing
     * a username, email, and password. The method validates
     * the input, checks for existing users with the same
     * username or email, and creates a new user account if the
     * input is valid. The password is securely hashed before
     * being stored in the database. The endpoint returns
     * appropriate HTTP status codes and messages based on the
     * outcome of the registration process.
     * @param registerRequest
     * @return
     */
    @PostMapping( "/register" )
    public ResponseEntity<?> register(
        @RequestBody RegisterRequest registerRequest )
    {
        if( registerRequest.getUsername() == null
            || registerRequest.getUsername().isBlank()
            || registerRequest.getEmail() == null
            || registerRequest.getEmail().isBlank()
            || registerRequest.getPassword() == null
            || registerRequest.getPassword().isBlank() )
        {
            return ResponseEntity.status( HttpStatus.BAD_REQUEST )
            .body( new ErrorResponse(
                "Username, email, and password are required!" ) );
        }

        String username = registerRequest.getUsername().trim();
        String email = registerRequest.getEmail().trim();
        String password = registerRequest.getPassword();

        if( userRepository.existsByUsername( username ) )
        {
            return ResponseEntity.status( HttpStatus.CONFLICT )
            .body( new ErrorResponse( "Username already exists!" ) );
        }

        if( userRepository.existsByEmail( email ) )
        {
            return ResponseEntity.status( HttpStatus.CONFLICT )
                .body( new ErrorResponse( "Email already exists!" ) );
        }

        User user = new User();
        user.setUsername( username );
        user.setEmail( email );
        user.setPassword( passwordEncoder.encode( password ) );
        user.setRole( AppRole.USER );

        userRepository.save( user );

        return ResponseEntity.status( HttpStatus.CREATED )
            .body( new MessageResponse( "User registered successfully!" ) );
    }


    /**
     * ============================================================
     *                          LOGIN ENDPOINT
     * ============================================================
     * This endpoint allows users to log in by providing their
     * username and password. The method validates the input,
     * checks the credentials against the database, and generates
     * a JWT token if the login is successful. It also issues a
     * refresh token for the user, which can be used to obtain new
     * tokens when the current one expires. The endpoint returns
     * appropriate HTTP status codes and messages based on the
     * outcome of the login attempt, including handling cases of
     * missing input and invalid credentials.
     * @param loginRequest
     * @return
     */
    @PostMapping( "/login" )
    public ResponseEntity< ? > login(
        @RequestBody LoginRequest loginRequest )
    {

        if( loginRequest.getUsername() == null
            || loginRequest.getUsername().isBlank()
            || loginRequest.getPassword() == null
            || loginRequest.getPassword().isBlank() )
        {
            return ResponseEntity.status( HttpStatus.BAD_REQUEST )
            .body( new ErrorResponse( "Username and password are required!" ) );
        }

        String username = loginRequest.getUsername().trim();
        String password = loginRequest.getPassword();

        Optional< User > found = userRepository
        .findByUsername( username );

        if( found.isEmpty() )
        {
            return ResponseEntity.status( HttpStatus.UNAUTHORIZED )
                .body( new ErrorResponse( "Invalid credentials!" ) );
        }

        User user = found.get();

        if( !passwordEncoder.matches( password,
            user.getPassword() ) )
        {
            return ResponseEntity.status( HttpStatus.UNAUTHORIZED )
            .body( new ErrorResponse( "Invalid credentials!" ) );
        }

        String token = jwtUtil.generateToken( username );
        String refreshToken = refreshTokenService
        .issue( user, Instant.now() );
        return ResponseEntity.ok( new AuthResponse
            ( token, refreshToken ) );
    }


    /**
     * ============================================================
     *                          REFRESH ENDPOINT
     * ============================================================
     * This endpoint allows users to refresh their JWT tokens by
     * providing a valid refresh token. The method validates the
     * input, checks the refresh token against the database, and
     * generates a new JWT token if the refresh token is valid.
     * It returns appropriate HTTP status codes and messages based
     * on the outcome of the refresh attempt, including handling
     * cases of missing input and invalid refresh tokens. This
     * endpoint is essential for maintaining user sessions without
     * requiring frequent logins, enhancing the user experience
     * while ensuring security through token validation.
     * @param refreshRequest
     * @return
     */
    @PostMapping( "/refresh" )
    public ResponseEntity< ? > refresh
    ( @RequestBody RefreshRequest refreshRequest )
    {
        if( refreshRequest == null
            || refreshRequest.refreshToken() == null
            || refreshRequest.refreshToken().isBlank() )
        {
            return ResponseEntity.status( HttpStatus.BAD_REQUEST )
            .body( new ErrorResponse( "Refresh token is required!" ) );
        }

        RefreshToken found = refreshTokenService
        .findValid( refreshRequest.refreshToken(),
        Instant.now() );

        if( found == null )
        {
            return ResponseEntity.status( HttpStatus.UNAUTHORIZED )
            .body( new ErrorResponse( "Invalid refresh token!" ) );
        }

        String newAccessToken = jwtUtil
        .generateToken( found.getUser().getUsername());

        return ResponseEntity.ok( new RefreshResponse( newAccessToken) );
    }

}
