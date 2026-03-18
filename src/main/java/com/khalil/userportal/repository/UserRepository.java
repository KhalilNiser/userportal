package com.khalil.userportal.repository;

/**
 * =================================================================
 *                      IMPORTS/DEPENDENCIES
 * =================================================================
 */
import org.springframework.data.jpa.repository.JpaRepository;
import com.khalil.userportal.model.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository< User, Long >
{
    Optional< User > findByUsername( String username );

    boolean existsByUsername( String username );

    boolean existsByEmail( String email );
}
