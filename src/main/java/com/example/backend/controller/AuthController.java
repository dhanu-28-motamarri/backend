package com.example.backend.controller;

import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.OtpService;
import com.example.backend.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final OtpService otpService;
    private final EmailService emailService;

    public AuthController(UserRepository userRepository, OtpService otpService, EmailService emailService) {
        this.userRepository = userRepository;
        this.otpService = otpService;
        this.emailService = emailService;
    }
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String role = payload.get("role");
        String firstName = payload.get("firstName");
        String email = payload.get("email");

        if (userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already exists"));
        }

        User newUser = new User(username, password, role, firstName, email);
        userRepository.save(newUser);
        return ResponseEntity.ok(newUser);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> loginRequest) {
        String identifier = loginRequest.get("username");
        String password = loginRequest.get("password");

        Optional<User> userOpt = userRepository.findByUsername(identifier);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(identifier);
        }

        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            return ResponseEntity.ok(userOpt.get());
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Invalid credentials"));
    }

    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<?> sendForgotPasswordOtp(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            // Check username if email is empty for some reason, but usually it's email
            userOpt = userRepository.findByUsername(email);
        }

        if (userOpt.isPresent()) {
            String actualEmail = userOpt.get().getEmail();
            if (actualEmail == null || actualEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Account does not have an attached email address limit."));
            }
            String otp = otpService.generateOtp(actualEmail);
            emailService.sendOtpEmail(actualEmail, otp);
            return ResponseEntity.ok(Map.of("message", "OTP sent. Please check your console/email for the code.", "email", actualEmail));
        }

        return ResponseEntity.status(404).body(Map.of("message", "User with that email/username not found"));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String otp = payload.get("otp");
        String newPassword = payload.get("newPassword");

        if (otpService.validateOtp(email, otp)) {
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setPassword(newPassword);
                userRepository.save(user);
                return ResponseEntity.ok(Map.of("message", "Password has been successfully changed."));
            }
            return ResponseEntity.status(404).body(Map.of("message", "Email not associated with an account."));
        }
        
        return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP."));
    }
}
