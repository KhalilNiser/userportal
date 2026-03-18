package com.khalil.userportal.repository;


/**
 * ===============================================================
 * Author: Khalil
 * Date: 2026-03-06
 * Project: userportal
 *                IMPORTS/DEPEMDEMCIES
 * ===============================================================
 */
import com.khalil.userportal.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.Optional;

/**
 * ===============================================================
 *                          CLASS DESCRIPTION
 * ===============================================================
 * The RefreshTokenRepository interface extends JpaRepository
 * to provide CRUD operations for RefreshToken entities. It
 * includes custom query methods to find a refresh token by
 * its hash and to delete expired refresh tokens based on their
 * expiration time. This repository is essential for managing
 * refresh tokens in the authentication system, allowing for
 * secure token handling and cleanup of expired tokens.
 */
public interface RefreshTokenRepository extends
JpaRepository< RefreshToken, Long >
{
    Optional< RefreshToken > findByTokenHash( String tokenHash );
    Optional< RefreshToken > findByTokenHashAndRevokedAtIsNull( String tokenHash );
    long deleteByExpiresAtBefore( Instant cutoff );
    long deleteByUser_Id( Long userId );
}
