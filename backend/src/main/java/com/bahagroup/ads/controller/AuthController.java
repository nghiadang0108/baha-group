package com.bahagroup.ads.controller;

import com.bahagroup.ads.entity.UserEntity;
import com.bahagroup.ads.repository.UserRepository;
import com.bahagroup.ads.security.JwtService;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostConstruct
    public void seedDefaultUsersIfEmpty() {
        if (userRepository.count() == 0) {
            UserEntity owner = new UserEntity();
            owner.setId("usr_owner_1");
            owner.setEmail("owner@bahagroup.vn");
            owner.setPasswordHash(passwordEncoder.encode("123456"));
            owner.setFullName("Cô Lan (Chủ Spa)");
            owner.setShopName("Lan Beauty & Spa TP.HCM");
            owner.setRole("OWNER");
            userRepository.save(owner);

            UserEntity admin = new UserEntity();
            admin.setId("usr_admin_1");
            admin.setEmail("admin@bahagroup.vn");
            admin.setPasswordHash(passwordEncoder.encode("123456"));
            admin.setFullName("Quản lý BAHA Ads");
            admin.setShopName("BAHA GROUP");
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }
    }

    public record RegisterRequest(String email, String password, String fullName, String shopName) {}
    public record LoginRequest(String email, String password) {}

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest req) {
        if (req.email() == null || req.email().isBlank() || req.password() == null || req.password().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", "Vui lòng nhập email hợp lệ và mật khẩu từ 6 ký tự trở lên."
            ));
        }
        if (userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "ok", false,
                    "error", "Email này đã được đăng ký."
            ));
        }

        UserEntity user = new UserEntity();
        user.setId("usr_" + UUID.randomUUID().toString().substring(0, 8));
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName() == null || req.fullName().isBlank() ? "Chủ cửa hàng" : req.fullName().trim());
        user.setShopName(req.shopName() == null || req.shopName().isBlank() ? "Cửa hàng của tôi" : req.shopName().trim());
        user.setRole("OWNER");
        userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "token", token,
                "user", userSummary(user)
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        if (req.email() == null || req.password() == null) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "error", "Thiếu email hoặc mật khẩu."));
        }
        UserEntity user = userRepository.findByEmailIgnoreCase(req.email().trim()).orElse(null);
        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "ok", false,
                    "error", "Email hoặc mật khẩu không chính xác."
            ));
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "token", token,
                "user", userSummary(user)
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof JwtService.JwtClaims claims)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("ok", false));
        }
        UserEntity user = userRepository.findById(claims.userId()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("ok", false));
        }
        return ResponseEntity.ok(Map.of("ok", true, "user", userSummary(user)));
    }

    private Map<String, Object> userSummary(UserEntity u) {
        return Map.of(
                "id", u.getId(),
                "email", u.getEmail(),
                "fullName", u.getFullName(),
                "shopName", u.getShopName() == null ? "" : u.getShopName(),
                "role", u.getRole()
        );
    }
}
