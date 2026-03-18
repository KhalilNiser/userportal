package com.khalil.userportal.controller;


/**
 * =====================================================
 * Author: Khalil
 * Date: 2026-03-07
 * Project: userportal
 *                  IMPORTS/DEPENDENCIES
 * =====================================================
 */
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class TestController
{
    // TEST END_POINT
    @GetMapping( "/ping" )
    public String testEndpoint()
    {
        System.out.println( ">>> HIT TEST /ping" );
        return "Public OK!";
    }


    // SECURE PING
    @GetMapping( "/api/secure/ping" )
    public String secureEndpoint()
    {
        System.out.println( ">>> HIT SECURE /ping" );
        return "Secure OK!";
    }


    // STRAY END_POINT
    @GetMapping( "/secure/ping" )
    public String strayEndpoint()
    {
        System.out.println( ">>> HIT STRAY /ping" );
        return "Stray OK!";
    }
}
