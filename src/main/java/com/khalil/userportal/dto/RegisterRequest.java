package com.khalil.userportal.dto;

public class RegisterRequest
{
    // PRIVATE VARIABLES
    private String username;
    private String email;
    private String password;


    // ============================================================
    //                          GETTERS/SETTERS
    // ============================================================

    //                  ======= GETTERS =======
    /**
     *
     * @return
     */
    public String getUsername()
    {
        return username;
    }

    /**
     *
     * @return
     */
    public String getEmail()
    {
        return email;
    }

    /**
     *
     * @return
     */
    public String getPassword()
    {
        return password;
    }


    //                  ======= SETTERS =======
    /**
     *
     * @param username
     */
    public void setUsername( String username )
    {
        this.username = username;
    }

    /**
     *
     * @param email
     */
    public void setEmail( String email )
    {
        this.email = email;
    }

    /**
     *
     * @param password
     */
    public void setPassword( String password )
    {
        this.password = password;
    }

}
