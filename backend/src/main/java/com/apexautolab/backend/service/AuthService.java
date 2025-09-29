package com.apexautolab.backend.service;

import com.apexautolab.backend.model.User;
import com.apexautolab.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;

    // --- SIGNUP ---
    public void prepareSignup(String fullName, String phone) {
        if (userRepository.findByPhone(phone).isPresent()) {
            throw new RuntimeException("Phone number already registered!");
        }
        otpService.generateOtp(phone);
    }

    public User completeSignup(String fullName, String phone, String otp, String password) {
        if (!otpService.verifyOtp(phone, otp)) {
            throw new RuntimeException("Invalid OTP!");
        }
        User user = User.builder()
                .fullName(fullName)
                .phone(phone)
                .password(password)
                .role("customer")
                .build();
        return userRepository.save(user);
    }

    // --- LOGIN ---
    public User login(String phone, String password) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Incorrect password!");
        }
        return user;
    }

    // --- HELPER METHODS FOR PASSWORD RESET ---
    public User getUserByPhone(String phone) {
        return userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found!"));
    }

    public void saveUser(User user) {
        userRepository.save(user);
    }
}
