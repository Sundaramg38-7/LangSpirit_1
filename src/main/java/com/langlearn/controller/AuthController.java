package com.langlearn.controller;

import com.langlearn.model.Setting;
import com.langlearn.model.User;
import com.langlearn.repository.SettingRepository;
import com.langlearn.repository.UserRepository;
import com.langlearn.service.ActivityService;
import com.langlearn.service.AuthService;
import com.langlearn.service.PasswordService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final UserRepository users;
    private final SettingRepository settings;
    private final AuthService auth;
    private final ActivityService activity;
    private final PasswordService passwords;

    public AuthController(UserRepository users, SettingRepository settings, AuthService auth,
                          ActivityService activity, PasswordService passwords) {
        this.users = users; this.settings = settings; this.auth = auth;
        this.activity = activity; this.passwords = passwords;
    }

    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String rawPassword = body.get("password");
        User user = email == null ? null : users.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElse(null);
        if (user == null || !passwords.matchesAndUpgrade(rawPassword, user.getPassword()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        if (!passwords.isBcrypt(user.getPassword())) {
            user.setPassword(passwords.encode(rawPassword));
            users.save(user);
        }
        String token = auth.createSession(user);
        activity.log(user.getName() + " (" + user.getRole() + ") logged in");
        return userResponse(user, token);
    }

    @PostMapping("/auth/register")
    public Map<String, Object> register(@RequestBody User body) {
        boolean allowed = settings.findById("allowRegistration")
                .map(s -> "true".equalsIgnoreCase(s.val)).orElse(true);
        if (!allowed) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Registration is disabled by admin");
        if (body.getName() == null || body.getName().isBlank() || body.getEmail() == null || body.getEmail().isBlank()
                || body.getPassword() == null || body.getPassword().length() < 8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email and password (minimum 8 characters) are required");
        String email = body.getEmail().trim().toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User user = users.save(new User(body.getName().trim(), email, passwords.encode(body.getPassword()), "LEARNER"));
        activity.log("New learner registered: " + user.getName());
        return userResponse(user, auth.createSession(user));
    }

    @PostMapping("/auth/logout")
    public void logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) { auth.logout(token); }

    @GetMapping("/settings/public")
    public Map<String, String> publicSettings() {
        Map<String, String> map = new HashMap<>();
        for (Setting setting : settings.findAll()) map.put(setting.name, setting.val);
        return map;
    }

    private Map<String, Object> userResponse(User user, String token) {
        Map<String, Object> map = new HashMap<>();
        map.put("token", token); map.put("id", user.getId()); map.put("name", user.getName()); map.put("role", user.getRole());
        return map;
    }
}