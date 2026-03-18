package com.khalil.userportal.model;


/**
 * =================================================================
 * Author: Khalil
 * Date: 2026-03-15
 * Project: userportal
 *                      IMPORTS/DEPENDENCIES
 * =================================================================
 */
import jakarta.persistence.*;
import com.khalil.userportal.security.authz.AppRole;

@Entity
@Table(name = "users")
public class User
{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( nullable = false, unique = true )
    private String username;

    @Column( nullable = false, unique = true )
    private String email;

    @Column( nullable = false )
    private String password;

    @Enumerated( EnumType.STRING )
    @Column( nullable = false )
    private AppRole role;

    /**
     * =============================================================
     *                          CONSTRUCTORS
     * =============================================================
     */

    // Unused default constructor
    public User()
    {
    }

    // Parameterized constructor
    public User(String username, String email,
        String password, AppRole role )
    {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }


    /**
     * =================================================================
     *                          Getters and Setters
     * =================================================================
    */
    public Long getId()
    {
        return id;
    }

    public void setId( Long id )
    {
        this.id = id;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername( String username )
    {
        this.username = username;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail( String email )
    {
        this.email = email;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword( String password )
    {
        this.password = password;
    }

    public AppRole getRole()
    {
        return role;
    }

    public void setRole( AppRole role )
    {
        this.role = role;
    }
}
