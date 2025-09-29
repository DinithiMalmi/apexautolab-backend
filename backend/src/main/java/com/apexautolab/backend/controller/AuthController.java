package com.apexautolab.backend.controller;

import com.apexautolab.backend.model.User;
import com.apexautolab.backend.service.AuthService;
import com.apexautolab.backend.service.OtpService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    // ------------------- SIGNUP -------------------

    // Step 1: Send OTP for signup
    @PostMapping("/signup/send-otp")
    public ResponseEntity<String> sendSignupOtp(@RequestBody SignupStep1 request) {
        authService.prepareSignup(request.getFullName(), request.getPhone());
        return ResponseEntity.ok("OTP sent to " + request.getPhone());
    }

    // Step 2: Verify OTP and complete signup
    @PostMapping("/signup/verify")
    public ResponseEntity<User> verifyAndSignup(@RequestBody SignupStep2 request) {
        User user = authService.completeSignup(
                request.getFullName(),
                request.getPhone(),
                request.getOtp(),
                request.getPassword()
        );
        return ResponseEntity.ok(user);
    }

    // ------------------- LOGIN -------------------
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody LoginRequest request) {
        User user = authService.login(request.getPhone(), request.getPassword());
        return ResponseEntity.ok(user);
    }

    // ------------------- RESET PASSWORD -------------------
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendResetOtp(@RequestBody OtpRequest request) {
        User user = authService.getUserByPhone(request.getPhone()); // check user exists
        otpService.generateOtp(request.getPhone());
        return ResponseEntity.ok("OTP sent to " + request.getPhone());
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        if (!otpService.verifyOtp(request.getPhone(), request.getOtp())) {
            throw new RuntimeException("Invalid OTP!");
        }

        User user = authService.getUserByPhone(request.getPhone());
        user.setPassword(request.getNewPassword()); // optional: hash password
        authService.saveUser(user);

        return ResponseEntity.ok("Password reset successful!");
    }

    // ------------------- DTOs -------------------
    @Data static class SignupStep1 { private String fullName; private String phone; }
    @Data static class SignupStep2 { private String fullName; private String phone; private String otp; private String password; }
    @Data static class LoginRequest { private String phone; private String password; }
    @Data static class OtpRequest { private String phone; }
    @Data static class ResetPasswordRequest { private String phone; private String otp; private String newPassword; }
}
