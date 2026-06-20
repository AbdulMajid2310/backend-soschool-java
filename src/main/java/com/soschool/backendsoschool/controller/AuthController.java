package com.soschool.backendsoschool.controller;

import com.soschool.backendsoschool.dto.ApiResponse;
import com.soschool.backendsoschool.model.User;
import com.soschool.backendsoschool.repository.UserRepository;
import com.soschool.backendsoschool.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final UserService userService;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody User user) {
        User savedUser = userService.createUser(user);
        ApiResponse<User> response = new ApiResponse<>("success", 201, "registrasi berhasil", savedUser);
        return  new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody User loginReq, HttpServletResponse response) {
        User user = userRepository.findByEmail(loginReq.getEmail())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        if (!encoder.matches(loginReq.getPassword(), user.getPassword())) {
            throw new RuntimeException("Periksa password atau email kembali");
        }

        Cookie cookie = new Cookie("refreshToken", jwtSecret);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        response.addCookie(cookie);

        ApiResponse<String> res = new ApiResponse<>("success", 200, "Berhasil login", null);
        return ResponseEntity.ok(res);
    }

    // 3. REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null || !refreshToken.equals("VALID_TOKEN_VALUE")) {
            ApiResponse<String> res = new ApiResponse<>("error", 401, "Refresh token tidak valid atau kadaluwarsa", null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
        }
        ApiResponse<String> res = new ApiResponse<>("success", 200, "access token baru berhasil di buat", null);
        return ResponseEntity.ok(res);
    }
}