package com.khalil.userportal.dto;

public class MessageResponse
{
    private String message;

    public MessageResponse( String message )
    {
        this.message = message;
    }


    /**
     * =============================================================
     *                  -----_____ GETTERS _____-----
     * =============================================================
     * Get the message.
     * @return
     */
    public String getMessage()
    {
        return message;
    }

}
