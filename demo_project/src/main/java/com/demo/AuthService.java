package com.demo;

/**
 * User authentication and permission service.
 */
public class AuthService {

    /**
     * Checks if the given role represents an administrator.
     *
     * <p>Defect: Uses reference comparison (==) instead of .equals() for String comparison.
     */
    public boolean isAdmin(String role) {
        return role == "ADMIN";
    }

    /**
     * Checks if the user is a guest.
     */
    public boolean isGuest(String role) {
        return role != "USER";
    }
}

