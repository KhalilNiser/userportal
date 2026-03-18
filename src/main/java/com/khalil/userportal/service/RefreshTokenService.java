package com.khalil.userportal.service;


/**
 * ===============================================================
 * Author: Khalil
 * Date: 2026-03-06
 * Project: userportal
 *                         IMPORTS/DEPEMDEMCIES
 * ===============================================================
 */
import com.khalil.userportal.model.RefreshToken;
import com.khalil.userportal.model.User;
import com.khalil.userportal.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;


/**
 * ===============================================================
 *                          CLASS DESCRIPTION
 * ===============================================================
 * The RefreshTokenService class provides methods for issuing,
 * validating, and revoking refresh tokens. It interacts with
 * the RefreshTokenRepository to manage refresh token entities
 * in the database. The service includes functionality to
 * generate secure refresh tokens, validate them against stored
 * hashes, and revoke tokens when necessary. This class is a
 * crucial part of the authentication system, enabling secure
 * token-based authentication and authorization for users.
 */
@Service
public class RefreshTokenService
{
    private static final long REFRESH_DAYS = 14;

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService( RefreshTokenRepository refreshTokenRepositoty )
    {
        this.refreshTokenRepository = refreshTokenRepositoty;
    }


    /**
     * Issues a new refresh token for the specified user.
     * The method generates a unique token string, hashes
     * it using SHA-256 for secure storage, and creates a
     * new RefreshToken entity.
     * The entity is then saved to the database, and the
     * raw token string is returned to the caller. This
     * token can be used by the client to request new access
     * tokens when the current access token expires.
     * @param user
     * @param now
     * @return
     */
    @Transactional
    public String issue( User user, Instant now )
    {
        String rawToken = UUID.randomUUID() + "." + UUID.randomUUID();
        String hash = sha256Hex( rawToken );

        RefreshToken entity = new RefreshToken
        (
            user, hash, now, now.plus( REFRESH_DAYS, ChronoUnit.DAYS ),
            null
        );

        refreshTokenRepository.save( entity );
        return rawToken;
    }


    /**
     * Finds a valid refresh token based on the provided raw token
     * string. The method first checks if the input token is null
     * or blank, returning null if it is. It then hashes the raw
     * token using SHA-256 and queries the repository for a matching
     * refresh token that has not been revoked. If a valid token is
     * found, it checks if the token has expired based on the current
     * time. If the token is valid and not expired, it is returned;
     * otherwise, null is returned. This method is essential for
     * validating refresh token requests and ensuring that only valid
     * tokens are accepted for issuing new access tokens.
     * @param rawRefreshToken
     * @param now
     * @return
     */
    @Transactional( readOnly = true )
    public RefreshToken findValid( String rawRefreshToken, Instant now )
    {
        if ( rawRefreshToken == null || rawRefreshToken.isBlank() )
        {
            return null;
        }

        String hash = sha256Hex( rawRefreshToken );

        return refreshTokenRepository.
        findByTokenHashAndRevokedAtIsNull( hash )
        .filter( rt -> !rt.isExpired( now ) )
        .orElse( null );
    }


    /**
     * Revokes the specified refresh token by setting its
     * revokedAt timestamp to the provided time. The
     * method updates the token entity and saves it back
     * to the database.
     * This is used to invalidate refresh tokens when they
     * are no longer needed or if they are suspected to be
     * compromised. By revoking a refresh token, the system
     * ensures that it cannot be used to obtain new access
     * tokens, enhancing the security of the authentication
     * system. The method is transactional to ensure that
     * the revocation process is atomic and consistent.
     * @param refreshToken
     * @param when
     */
    @Transactional
    public void revoke( RefreshToken refreshToken, Instant when )
    {
        refreshToken.revoke( when );
        refreshTokenRepository.save( refreshToken );
    }


    /**
     * Revokes all refresh tokens associated with the
     * specified user ID. The method deletes all refresh
     * tokens for the user from the database.
     * This is typically used when a user logs out or when
     * their account is compromised, thus ensuring that all
     * existing refresh tokens are invalidated and cannot
     * be used to obtain new access tokens.
     * The method is transactional to ensure that the
     * revocation process is atomic and consistent.
     * @param userId
     */
    @Transactional
    public void revokeAllForUser( Long userId )
    {
        refreshTokenRepository.deleteByUser_Id( userId );
    }


    /**
     * Utility method to hash a string using SHA-256 and
     * return the hexadecimal representation of the hash.
     * This is used for securely storing and comparing
     * refresh tokens.
     * @param value
     * @return
     */
    private static String sha256Hex( String value )
    {
        try
        {
            MessageDigest messageDigest = MessageDigest
            .getInstance( "SHA-256" );
            byte[] hashBytes = messageDigest
            .digest( value.getBytes( StandardCharsets.UTF_8 ) );

            return HexFormat.of().formatHex( hashBytes );
        }
        catch ( NoSuchAlgorithmException ex )
        {
            throw new IllegalStateException(
                "SHA-256 algorithm not available", ex );
        }
    }

}
