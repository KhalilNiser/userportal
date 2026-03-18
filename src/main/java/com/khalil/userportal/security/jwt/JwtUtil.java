
package com.khalil.userportal.security.jwt;


/**
 * ===============================================================
 *                      IMPORTS/DEPENDENCIES
 * ===============================================================
 */
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil
{
    /**
     * ===============================================================
     *                     PRIVATE FINAL VARIABLES
     * ===============================================================
     * —› The "secretKey" is a cryptographic key used to sign
     * and verify JWTs (JSON Web Tokens).
     * —› The "jwtExpiration" is a long value that represents
     * the expiration time of the JWT in milliseconds.
     */
    private final SecretKey secretKey;
    private final long jwtExpiration;


    /**
     * ===============================================================
     *                    CONSTRUCTOR
     * ===============================================================
     * Constructor for the "JwtUtil" class that initializes
     * the secret key and JWT expiration time.
     * @param secret The secret key used to sign and verify
     * JWTs.
     * @param jwtExpiration The expiration time of the JWT
     * in milliseconds.
     */
    public JwtUtil(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration}") long jwtExpiration
    )
    {
        this.secretKey = Keys.hmacShaKeyFor( secret
            .getBytes( StandardCharsets.UTF_8 ) );
        this.jwtExpiration = jwtExpiration;
    }


    /**
     * ===============================================================
     *                     GENERATE_TOKEN METHOD
     * ===============================================================
     * This method generates a JWT token for a given
     * username.
     * @param username The username for which the
     * token is generated.
     * @return A JWT token as a String.
     */
    public String generateToken( String username )
    {
        return Jwts.builder()
            .subject( username )
            .issuedAt( new Date() )
            .expiration( new Date( System.currentTimeMillis() + jwtExpiration ) )
            .signWith( secretKey )
            .compact();
    }


    /**
     * ===============================================================
     *                     EXTRACT_USERNAME METHOD
     * ===============================================================
     * This method extracts the username from a given
     * JWT token.
     * @param token The JWT token from which the username
     * is extracted.
     * @return The username as a String.
     */
    public String extractUsername( String token )
    {
        return Jwts.parser()
            .verifyWith( secretKey )
            .build()
            .parseSignedClaims(token )
            .getPayload()
            .getSubject();
    }


    /**
     * ===============================================================
     *                     VALIDATE_TOKEN METHOD
     * ===============================================================
     * This method validates a given JWT token.
     * @param token The JWT token to be validated.
     * @return True if the token is valid, false otherwise.
     */
    public boolean validateToken( String token )
    {
        try
        {
            extractUsername( token );
            return true;
        }
        catch( Exception e )
        {
            // Log the exception or handle it as needed
            return false;
        }
    }
}
