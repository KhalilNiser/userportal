package com.khalil.userportal.security.authz;


/**
 * =================================================================
 *                          PERMISSION ENUM
 * =================================================================
 * Author: Khalil
 * Date: 2026-03-15
 * Project: userportal
 * =================================================================
 * This enum defines the various permissions that can be
 * assigned to roles within the application.
 * Each permission represents a specific action or access
 * level that can be granted to users.
 * =================================================================
 */
public enum Permission
{
    // USER_DOMAIN PERMISSIONS
    USER_READ,
    USER_CREATE,
    USER_UPDATE,
    USER_DELETE,
    PROFILE_UPDATE,

    // GENERAL APPLICATION PERMISSIONS
    DASHBOARD_ACCESS,
    SETTINGS_UPDATE,
    ADMIN_PANEL_ACCESS,

    // SECURITY ADMINISTRATION PERMISSIONS
    PERMISSION_READ,
    PERMISSION_WRITE,
    PERMISSION_DELETE
}
