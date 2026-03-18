package com.khalil.userportal;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import com.khalil.userportal.model.User;
import com.khalil.userportal.repository.UserRepository;
import com.khalil.userportal.repository.RefreshTokenRepository;
import com.khalil.userportal.security.authz.AppRole;


/**
 * ==============================================================
 * ========== AUTHENTICATION AND AUTHORIZATION TESTS ==========
 * ==============================================================
 * Integration tests for authentication and authorization.
 * These tests cover various scenarios related to the
 * /auth/login endpoint and access to protected endpoints.
 * They ensure authentication works correctly, unauthorized
 * access is denied, and access with valid credentials but
 * insufficient permissions is forbidden. They also test
 * that logging in with wrong credentials or invalid users
 * is denied, and the tokens returned by the login endpoint
 * are in the expected JWT format. Finally, they test
 * accessing secure endpoints with invalid tokens is denied,
 * and that accessing secure endpoints with valid tokens but
 * without the required roles is forbidden.
 * Note: These tests assume certain security configurations
 * and user roles, so they may need to be adjusted based on
 * the actual implementation of the security in the
 * application.
 */
@SpringBootTest
@AutoConfigureMockMvc
public class AuthIntegrationTest
{

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private RefreshTokenRepository refreshTokenRepository;


    /**
     * ===============================================================
     *                  ========== TEST SETUP ==========
     * ==============================================================
     * Sets up the test environment by clearing the user
     * and refresh token repositories and creating a
     * default test user with known credentials.
     */
    @BeforeEach
    void setUp()
    {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();

        user.setUsername("testuser");
        user.setEmail( "testuser@example.com" );
        user.setPassword(passwordEncoder.encode("testpassword123"));
        user.setRole( AppRole.USER );

        userRepository.save(user);
    }


    /**
     * ===============================================================
     * ========== AUTHENTICATION TESTS ==========
     * ===============================================================
     * Tests the /auth/login endpoint and the secure
     * /api/secure/ping endpoint to ensure that authentication
     * works correctly.
     */
    @Test
    void login_returnsToken() throws Exception
    {
        var body =
            """
            {
                "username": "testuser",
                "password": "testpassword123"
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )

            .andExpect( status().isOk() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.token" ).isNotEmpty() )
            .andExpect( jsonPath( "$.refreshToken" ).isNotEmpty() );
    }


    /**
     * ===============================================================
     * ========== UNAUTHORIZED ACCESS TESTS ==========
     * ===============================================================
     * Tests that unauthorized access to protected
     * endpoints is denied.
     */
    @Test
    void unauthorizedAccess_isDenied() throws Exception
    {
        mockMvc.perform( get( "/api/secure/users" ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * ==============================================================
     *              ========== INVALID TOKEN TESTS ==========
     * ==============================================================
     * Tests that accessing a secure endpoint with an
     * invalid token is denied. This ensures that the
     * security configuration correctly validates
     * tokens and does not allow access with invalid
     * credentials.
     * @throws Exception
     */
    @Test
    void invalidToken_isUnauthorized() throws Exception
    {
        mockMvc.perform( get( "/api/secure/users" )
            .header( "Authorization", "Bearer invalidtoken" ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * ==============================================================
     *              ========== FORBIDDEN ACCESS TESTS ==========
     * ==============================================================
     * Tests that access to protected endpoints with valid
     * credentials but insufficient permissions is denied.
     *
     * Note: This test assumes that the /api/secure/ping
     * endpoint requires a role that the default test user
     * does not have. In a real application, you would need
     * to set up your security configuration and user roles
     * accordingly for this test to be meaningful.
     * @throws Exception
     */
    @Test
    void authenticatedWithoutAdminRole_isForbidden() throws Exception
    {
        mockMvc.perform( get( "/api/secure/ping" )
            .with( org.springframework.security.test.web
                .servlet.request.SecurityMockMvcRequestPostProcessors.jwt() ) )
            .andExpect( status().isForbidden() );
    }


    /**
     * =============================================================
     *          ========== AUTHORIZED ACCESS TESTS ==========
     * =============================================================
     * Tests that accessing a secure endpoint with valid
     * credentials and the required role is successful.
     * This ensures that the security configuration
     * correctly allows access to authorized users.
     * Note: This test assumes that the /api/secure/ping
     * endpoint requires the ROLE_ADMIN authority, and
     * that the test user does not have this role by
     * default. In a real application, you would need to
     * set up your security configuration and user roles
     * accordingly for this test to be meaningful.
     * @throws Exception
     */
    @Test
    void authenticatedWithAdminRole_isOk() throws Exception
    {
        mockMvc.perform( get( "/api/secure/ping" )
            .with( org.springframework.security.test.web
                .servlet.request.SecurityMockMvcRequestPostProcessors.jwt()
            .authorities( new org.springframework.security.core.authority
            .SimpleGrantedAuthority( "ROLE_ADMIN" ) ) ) )
            .andExpect( status().isOk() );
    }


    /**
     * ===============================================================
     * ========== WRONG CREDENTIALS TESTS ==========
     * ===============================================================
     * Tests that logging in with wrong credentials is denied.
     * @throws Exception
     */
    @Test
    void login_withWrongPassword_isUnauthorized()
    throws Exception
    {
        var body =
            """
            {
                "username": "testuser",
                "password": "wrongpassword"
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isUnauthorized() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.message" )
            .value( "Invalid credentials!" ) );
    }


    /**
     * ===============================================================
     * ========== INVALID USER TESTS ==========
     * ===============================================================
     * Tests that logging in with an invalid user is denied.
     * @throws Exception
     */
    @Test
    void login_withInvalidUser_isUnauthorized()
    throws Exception
    {
        var body =
            """
            {
                "username": "invaliduser",
                "password": "testpassword123"
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * ===============================================================
     * ========== EMPTY CREDENTIALS TESTS ==========
     * ===============================================================
     * Tests that logging in with empty credentials is denied.
     * @throws Exception
     */
    @Test
    void login_withEmptyCredentials_isBadRequest()
    throws Exception
    {
        var body =
            """
            {
                "username": "",
                "password": ""
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isBadRequest() );
    }


    /**
     * ===============================================================
     * ========== MISSING PASSWORD TESTS ==========
     * ===============================================================
     * Tests that logging in with a missing password is denied.
     * This ensures that the validation for the login request
     * is working correctly and that both username and password
     * are required.
     * @throws Exception
     */
    @Test
    void login_withMissingPassword_isBadRequest()
    throws Exception
    {
        var body =
            """
            {
                "username": "testuser"
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isBadRequest() );
    }


    /**
     * ===============================================================
     * ========== MISSING USERNAME TESTS ==========
     * ===============================================================
     * Tests that logging in with a missing username is denied.
     * This ensures that the validation for the login request
     * is working correctly and that both username and password
     * are required.
     * @throws Exception
     */
    @Test
    void login_withMissingUsername_isBadRequest()
    throws Exception
    {
        var body =
            """
            {
                "password": "testpassword123"
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isBadRequest() );
    }


    /**
     * ==============================================================
     * ========== JWT FORMAT TESTS ==========
     * ==============================================================
     * Tests that the token returned by the login endpoint is in
     * the expected JWT format. This ensures that the token is
     * correctly generated and can be used for authentication in
     * subsequent requests.
     * @throws Exception
     */
    @Test
    void login_returnsJwtLikeToken() throws Exception
    {
        var body =
            """
            {
                "username": "testuser",
                "password": "testpassword123"
            }
            """;

        mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isOk() )
            .andExpect( jsonPath("$.token",
            matchesPattern(
                "^[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+$" )) );
    }


    /**
     * ===============================================================
     * ========== INVALID TOKEN TESTS ==========
     * ===============================================================
     * Tests that accessing a secure endpoint with an invalid token is denied.
     * @throws Exception
     */
    @Test
    void securePing_withInvalidToken_isUnauthorized()
    throws Exception
    {
        mockMvc.perform( get( "/api/secure/ping" )
            .header( "Authorization", "Bearer invalidtoken" ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * ==============================================================
     * ========== EMPTY TOKEN TESTS ==========
     * ==============================================================
     * Tests that accessing a secure endpoint with an empty
     * token is denied. This ensures that the security
     * configuration correctly validates the presence of a
     * token and does not allow access without one.
     * @throws Exception
     */
    @Test
    void securePing_withEmptyToken_isUnauthorized()
    throws Exception
    {
        mockMvc.perform( get( "/api/secure/ping" )
            .header( "Authorization", "Bearer " ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * ===============================================================
     * ========== SECURE ENDPOINT TESTS ==========
     * ===============================================================
     * Tests the /api/secure/ping endpoint to ensure that
     * it requires authentication and that it works
     * correctly when a valid token is provided.
     * @throws Exception
     */
    @Test
    void securePing_withoutToken_isUnauthorized()
    throws Exception
    {
        mockMvc.perform( get( "/api/secure/ping" ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * =============================================================
     * ========== SECURE ENDPOINT TESTS ==========
     * =============================================================
     * Tests that accessing a secure endpoint with a token that
     * does not have the "Bearer " prefix is denied. This
     * ensures that the security configuration correctly
     * validates the format of the token and does not allow access
     * with improperly formatted tokens.
     * @throws Exception
     */
    @Test
    void securePing_withTokenWithoutBearerPrefix_isUnauthorized()
    throws Exception
    {
        var loginBody =
            """
            {
                "username": "testuser",
                "password": "testpassword123"
            }
            """;

        String responseJson = mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( loginBody ) )
            .andExpect( status().isOk() )
            .andReturn()
            .getResponse()
            .getContentAsString();

        var node = objectMapper.readTree( responseJson );

        String token = node.get( "token" ).asText();

        if (token == null || token.isBlank() )
        {
            throw new IllegalStateException(
                "Login response does not contain a token!" );
        }

        mockMvc.perform( get( "/api/secure/ping" )
            .header( "Authorization", "Token " + token ) )
            .andExpect( status().isUnauthorized() );
    }


    /**
     * ===============================================================
     * ========== VALID TOKEN TESTS ==========
     * ===============================================================
     * Tests that accessing a secure endpoint with a valid
     * token is successful. This ensures that the security
     * configuration correctly allows access to authenticated
     * users with valid tokens.
     * @throws Exception
     */
    @Test
    void securePing_withValidTokenWithoutAdminRole_isForbidden()
    throws Exception
    {
        var loginBody =
            """
            {
                "username": "testuser",
                "password": "testpassword123"
            }
            """;

        String responseJson = mockMvc.perform( post("/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( loginBody ) )
            .andExpect( status().isOk() )
            .andReturn()
            .getResponse()
            .getContentAsString();

        var node = objectMapper.readTree( responseJson );

        String token = node.get( "token" ).asText();

        if (token == null || token.isBlank() )
        {
            throw new IllegalStateException(
                "Login response does not contain a token!" );
        }

        mockMvc.perform( get( "/api/secure/ping" )
            .header( "Authorization", "Bearer " + token ) )
            .andExpect( status().isForbidden() );
    }


    /**
     * ==============================================================
     * ========== REFRESH TOKEN TESTS ==========
     * ==============================================================
     * Tests the /auth/refresh endpoint to ensure that it allows
     * users to obtain new access tokens using valid refresh tokens.
     * This test logs in to obtain a refresh token, then uses that
     * refresh token to request a new access token, and verifies that
     * the new access token is returned successfully. It also checks
     * that the refresh token is present in the login response and is
     * not empty, ensuring that the login endpoint is correctly
     * issuing refresh tokens. This test is crucial for verifying the
     * token refresh functionality, which is important for maintaining
     * user sessions without requiring frequent logins, while ensuring
     * security through token validation.
     * @throws Exception
     */
    @Test
    void refresh_withValidRefreshToken_returnsNewAccessToken()
    throws Exception
    {
        var loginBody =
            """
            {
                "username": "testuser",
                "password": "testpassword123"
            }
            """;

        String loginResponseJson = mockMvc.perform( post( "/auth/login" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( loginBody ) )
            .andExpect( status().isOk() )
            .andReturn()
            .getResponse()
            .getContentAsString();

            var loginNode = objectMapper.readTree( loginResponseJson );

            String refreshToken = loginNode
            .get( "refreshToken" ).asText();

            if( refreshToken == null || refreshToken.isBlank() )
            {
                throw new IllegalStateException(
                    "Login response does not contain a refresh token!"
                );
            }

            String refreshBody =
            """
            {
            "refreshToken": "%s"}
            """.formatted( refreshToken );

        mockMvc.perform( post( "/auth/refresh" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( refreshBody ) )
            .andExpect( status().isOk() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.token" ).isNotEmpty() );

    }


    /**
     * ==============================================================
     * ========== INVALID REFRESH TOKEN TESTS ==========
     * ==============================================================
     * Tests that using an invalid refresh token to obtain a new
     * access token is denied. This ensures that the /auth/refresh
     * endpoint correctly validates the refresh token and does not
     * allow access with invalid tokens, maintaining the security
     * of the token refresh process.
     * @throws Exception
     */
    @Test
    void refresh_withInvalidRefreshToken_returnsUnauthorized()
    throws Exception
    {
        String refreshBody =
            """
            {
                "refreshToken": "not-a-real-refresh-token"
            }
            """;


        mockMvc.perform( post( "/auth/refresh" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( refreshBody ) )
            .andExpect( status().isUnauthorized() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.message" )
            .value( "Invalid refresh token!" ) );
    }


    /**
     * ===============================================================
     * ========== REGISTER NEW USER TESTS ==========
     * ===============================================================
     * Tests that registering a new user with valid credentials is
     * successful. This ensures that the /auth/register endpoint
     * correctly creates new users when provided with valid input,
     * and that it returns the appropriate HTTP status code and
     * response message upon successful registration.
     */
    @Test
    void register_withValidNewUser_returnsCreated()
    throws Exception
    {
        var body =
            """
            {
                "username": "newuser123",
                "email": "newuser123@example.com",
                "password": "newpassword123"
            }
            """;

        mockMvc.perform( post( "/auth/register" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isCreated() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.message" )
            .value( "User registered successfully!" ) );
    }


    /**
     * ==============================================================
     * ========== REGISTER EXISTING USER TESTS ==========
     * ==============================================================
     * Tests that registering a new user with an existing
     * username is denied. This ensures that the /auth/register
     * endpoint correctly  validates the uniqueness of usernames
     * and does not allow the creation of multiple accounts with
     * the same username, which is important for maintaining data
     * integrity and preventing user confusion. The test creates
     * a user with a specific username, then attempts to register
     * another user with the same username, and verifies that the
     * response indicates a conflict due to the existing username.
     * This helps ensure that the registration process enforces
     * the necessary constraints on user data.
     * @throws Exception
     */
    @Test
    void register_withExistingUsername_returnsConflict()
    throws Exception
    {
        User existingUser = new User();
        existingUser.setUsername( "takenuser123" );
        existingUser.setEmail( "different@example.com" );
        existingUser.setPassword( passwordEncoder
            .encode( "testPassword123" ) );
        existingUser.setRole( AppRole.USER );
        userRepository.save( existingUser );

        var body =
            """
            {
                "username": "takenuser123",
                "email": "newemail@example.com",
                "password": "newpassword123"
            }
            """;

        mockMvc.perform( post( "/auth/register" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isConflict() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.message" )
            .value( "Username already exists!" ) );
    }


    /**
     * ==============================================================
     * ========== REGISTER EXISTING EMAIL TESTS ==========
     * ==============================================================
     * Tests that registering a new user with an existing email
     * is denied. This ensures that the /auth/register endpoint
     * correctly validates the uniqueness of email addresses and
     * does not allow the creation of multiple accounts with the
     * same email address.
     * @throws Exception
     */
    @Test
    void register_withExistingEmail_returnsConflict()
    throws Exception
    {
        User existingUser = new User();
        existingUser.setUsername( "differentuser" );
        existingUser.setEmail( "taken@example.com" );
        existingUser.setPassword( passwordEncoder
            .encode( "testpassword123" ) );
        existingUser.setRole( AppRole.USER );
        userRepository.save( existingUser );

        var body =
            """
            {
                "username": "newuser456",
                "email": "taken@example.com",
                "password": "newpassword123"
            }
            """;

        mockMvc.perform( post( "/auth/register" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isConflict() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.message" )
            .value( "Email already exists!" ) );
    }


    @Test
    void register_withEmptyFields_returnsBadRequest()
    throws Exception
    {
        var body =
            """
            {
                "username": "",
                "email": "",
                "password": ""
            }
            """;

        mockMvc.perform( post( "/auth/register" )
            .contentType( MediaType.APPLICATION_JSON )
            .content( body ) )
            .andExpect( status().isBadRequest() )
            .andExpect( content()
            .contentTypeCompatibleWith( MediaType.APPLICATION_JSON ) )
            .andExpect( jsonPath( "$.message" )
            .value( "Username, email, and password are required!" ) );
    }

}
