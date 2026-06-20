package com.soschool.backendsoschool.controller;

import com.soschool.backendsoschool.model.User;
import com.soschool.backendsoschool.repository.UserRepository;
import com.soschool.backendsoschool.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.createUser(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody User loginReq, HttpServletResponse response) {
        User user = userRepository.findByEmail(loginReq.getEmail())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        if (encoder.matches(loginReq.getPassword(), user.getPassword())) {
            // Buat Cookie Refresh Token
            Cookie cookie = new Cookie("refreshToken", "JWT_SECRET_TOKEN");
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            response.addCookie(cookie);
            return "Login sukses";
        }
        return "Password salah";
    }

    // 3. REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null || !refreshToken.equals("VALID_TOKEN_VALUE")) {
            return ResponseEntity.status(401).body("Refresh token tidak valid atau kadaluwarsa");
        }
        // Logika: Generate Access Token baru di sini
        return ResponseEntity.ok("Access token baru berhasil dibuat");
    }
}