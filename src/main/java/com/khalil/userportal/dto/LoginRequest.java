package com.khalil.userportal.dto;

public class LoginRequest
{
    // PRIVATE VARIABLES
    private String username;
    private String password;


    // ============================================================
    //                          GETTERS/SETTERS
    // ============================================================


    //                  ====== GETTERS =======
    /**
     *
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
    public String getPassword()
    {
        return password;
    }


    //                  ======= SETTERS =======
    /**
     *
     */
    public void setUsername( String username )
    {
        this.username = username;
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
