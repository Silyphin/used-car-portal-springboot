package com.autoxpress.usedcarportal.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class ManualPasswordCreate {
    public static void main(String[] args) {
        // Create a BCryptPasswordEncoder instance (matches SecurityConfig)
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Define the raw password you want to encode
        String rawPassword = "admin123"; // Replace with your desired password

        // Encode the password
        String encodedPassword = encoder.encode(rawPassword);

        // Print the encoded password
        System.out.println("Raw Password: " + rawPassword);
        System.out.println("Encoded Password: " + encodedPassword);
    }
}