package com.autoxpress.usedcarportal.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "admin123"; // Replace with the password you're using
        String encodedPassword = "$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewVyVX3/x6VgRDCG";
        System.out.println(encoder.matches(rawPassword, encodedPassword));
    }
}