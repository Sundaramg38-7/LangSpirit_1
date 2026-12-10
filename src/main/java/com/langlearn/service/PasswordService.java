package com.langlearn.service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
/** Centralizes password hashing and legacy password migration. */
@Service
public class PasswordService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public String encode(String rawPassword) { return encoder.encode(rawPassword); }
    public boolean matchesAndUpgrade(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) return false;
        return isBcrypt(storedPassword) ? encoder.matches(rawPassword, storedPassword) : rawPassword.equals(storedPassword);
    }
    public boolean isBcrypt(String value) {
        return value != null && (value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$"));
    }
}