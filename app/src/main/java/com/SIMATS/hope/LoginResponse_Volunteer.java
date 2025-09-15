package com.SIMATS.hope;

public class LoginResponse_Volunteer {
    private String status;
    private String message;
    private User user;

    public static class User {
        private int id;
        private String full_name; // Must match JSON response exactly
        private String phone;

        // Getters
        public int getId() { return id; }
        public String getFull_name() { return full_name; } // Note: matches JSON field
        public String getPhone() { return phone; }
    }

    // Getters
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public User getUser() { return user; }
}