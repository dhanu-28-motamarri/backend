package com.example.backend.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {
    // Stores email -> OTP
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    public String generateOtp(String email) {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // 6 digit OTP
        String otpStr = String.valueOf(otp);
        otpStorage.put(email, otpStr);
        return otpStr;
    }

    public boolean validateOtp(String email, String otp) {
        String storedOtp = otpStorage.get(email);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStorage.remove(email); // consume OTP
            return true;
        }
        return false;
    }
}
