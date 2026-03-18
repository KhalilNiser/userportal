package com.khalil.userportal.model;


/**
 * ===============================================================
 * Author: Khalil
 * Date: 2024-06-01
 * Project: userportal
 *                          IMPORTS/DEPEMDEMCIES
 * ===============================================================
 */
import jakarta.persistence.*;
import java.time.Instant;


@Entity
@Table
(
    name = "refresh_tokens",
    indexes =
    {
        @Index( name = "idx_refresh_tokens_user_id",
        columnList = "user_id" ),
        @Index( name = "idx_refresh_tokens_expires_at",
        columnList = "expires_at" )
    }
)
/**
 * ===============================================================
 *                          CLASS DESCRIPTION
 * ===============================================================
 * The RefreshToken class represents a refresh token
 * entity in the application's data model. It is used
 * to manage refresh tokens for user authentication
 * and authorization. Each refresh token is associated
 * with a specific user and has a defined expiration time.
 */
public class RefreshToken
{
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    /**
     * The actual token string, which should be unique
     * and securely generated.
     * This field is critical for the security of the
     * refresh token mechanism, as it will be used to
     * validate refresh token requests.
     */
    @ManyToOne( optional = false, fetch = FetchType.LAZY )
    @JoinColumn( name = "user_id", nullable = false )
    private User user;

    /**
     * The expiration time of the refresh token. This is
     * used to determine when the token is no longer valid.
     */
    @Column( name = "token_hash", nullable = false,
    length = 255, unique = true )
    private String tokenHash;

    @Column( name = "issued_at", nullable = false )
    private Instant issuedAt;

    @Column( name = "expires_at", nullable = false )
    private Instant expiresAt;

    /**
     * The time when the refresh token was revoked. This is
     * used to determine if the token has been invalidated.
     */
    @Column( name = "revoked_at" )
    private Instant revokedAt;


    /**
     * ===============================================================
     *                          CONSTRUCTORS
     * ===============================================================
     */

    /**
     * Default constructor for JPA. Pprotected to
     * prevent direct  instantiation.
     */
    protected RefreshToken(){}

    /**
     * Constructor to create a new RefreshToken instance
     * with the specified parameters.
     * @param user
     * @param tokenHash
     * @param issuedAt
     * @param expiresAt
     * @param revokedAt
     */
    public RefreshToken
    (
        User user, String tokenHash,
        Instant issuedAt, Instant expiresAt,
        Instant revokedAt
    )
    {
        this.user = user;
        this.tokenHash = tokenHash;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
    }


    /**
     * ===============================================================
     *                          GETTERS & SETTERS
     * ===============================================================
     */
    public Long getId()
    {
        return id;
    }

    public User getUser()
    {
        return user;
    }

    public String getTokenHash()
    {
        return tokenHash;
    }

    public Instant getIssuedAt()
    {
        return issuedAt;
    }

    public Instant getExpiresAt()
    {
        return expiresAt;
    }

    public Instant getRevokedAt()
    {
        return revokedAt;

    }

    //                  ======= END_GETTERS =======

    public void revoke( Instant when )
    {
        this.revokedAt = when;
    }

    public boolean isExpired( Instant now )
    {
        return expiresAt.isBefore( now );
    }
}
