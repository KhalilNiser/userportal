package com.khalil.userportal.security.authz;


/**
 * =================================================================
 * Author: Khalil
 * Date: 2026-03-16
 * Project: userportal
 *                         IMPORTS/DEPENDENCIES
 * =================================================================
 */
import java.util.EnumSet;
import java.util.Set;

/**
 * =================================================================
 *                          ROLE PERMISSIONS
 * =================================================================
 * Author: Khalil
 * Date: 2026-03-16
 * Project: userportal
 * =================================================================
 * This class defines the permissions associated with
 * each role in the application. Roles are mapped to
 * their respective permissions using a switch statement.
 * This allows for a clear and centralized management of
 * role-based access control.
 * =================================================================
 */
public final class RolePermissions
{
    // Private constructor to prevent instantiation.
    private RolePermissions()
    {

    }

    /**
     * Returns the set of permissions associated
     * with the given role.
     */
    public static Set< Permission > permissionsFor( AppRole role )
    {
        return switch ( role )
        {
            // Define permissions for USER role
            case USER -> EnumSet.of
            (
                Permission.USER_READ,
                Permission.PROFILE_UPDATE,
                Permission.DASHBOARD_ACCESS
            );

            // Define permissions for ADMIN role
            case ADMIN -> EnumSet.of
            (
                Permission.USER_READ,
                Permission.USER_CREATE,
                Permission.USER_UPDATE,
                Permission.USER_DELETE,

                Permission.PROFILE_UPDATE,

                Permission.DASHBOARD_ACCESS,
                Permission.SETTINGS_UPDATE,
                Permission.ADMIN_PANEL_ACCESS,

                Permission.PERMISSION_READ,
                Permission.PERMISSION_WRITE,
                Permission.PERMISSION_DELETE

            );
        };

    }

}
