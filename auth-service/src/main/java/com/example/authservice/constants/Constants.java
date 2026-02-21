package com.example.authservice.constants;


public class Constants {

    // JWT Configuration
    public static final String JWT_SECRET = "${jwt.secret:mySecretKey123456789012345678901234567890}";
    public static final long JWT_EXPIRATION = 86400000; // 24 hours
    public static final long REFRESH_TOKEN_EXPIRATION = 604800000; // 7 days
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";

    // Roles
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    // API Messages
    public static final String USER_REGISTERED_SUCCESS = "User registered successfully";
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String TOKEN_REFRESHED_SUCCESS = "Token refreshed successfully";
    public static final String LOGOUT_SUCCESS = "Logout successful";

    // Error Messages
    public static final String USER_ALREADY_EXISTS = "User with this email already exists";
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String INVALID_TOKEN = "Invalid or expired token";
    public static final String UNAUTHORIZED_ACCESS = "Unauthorized access";

    private Constants() {
        throw new IllegalStateException("Utility class");
    }
}