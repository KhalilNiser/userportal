package com.khalil.userportal.controller;


/**
     * ============================================================
     *                          IMPORTS/DEPENDENCIES
     * ============================================================
     */
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.http.converter.HttpMessageNotReadableException;
    import org.springframework.web.bind.annotation.ExceptionHandler;
    import org.springframework.web.bind.annotation.RestControllerAdvice;
    import java.util.LinkedHashMap;
    import java.util.Map;

@RestControllerAdvice
public class DebugExceptionHandler
{

    @ExceptionHandler( HttpMessageNotReadableException.class )
    public ResponseEntity< Map< String, Object > >
    handleHttpMessageNotReadable( HttpMessageNotReadableException ex )
    {
        Map< String, Object > response = new LinkedHashMap<>();
        response.put( "errorType", ex.getClass().getSimpleName() );
        response.put( "message", ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage() );
        return ResponseEntity.status( HttpStatus.BAD_REQUEST ).body( response );
    }


    @ExceptionHandler( Exception.class )
    public ResponseEntity< Map< String, Object > >
    handleAnyException( Exception ex )
    {
        Map< String, Object > response = new LinkedHashMap<>();
        response.put( "errorType", ex.getClass().getSimpleName() );
        response.put( "message", ex.getMessage() );
        return ResponseEntity.status( HttpStatus.INTERNAL_SERVER_ERROR )
        .body( response );
    }
}
