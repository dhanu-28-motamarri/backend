package com.example.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendOtpEmail(String to, String otp) {
        System.out.println("=============================================");
        System.out.println("DEV LOGGER: Generated OTP for " + to + " is: " + otp);
        System.out.println("=============================================");
        
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("assignment-portal@example.com");
                message.setTo(to);
                message.setSubject("Your Assignment Portal Registration OTP");
                message.setText("Welcome to the Assignment Portal! Your One-Time Password (OTP) for registration is: " + otp + "\n\nThis code will expire shortly.");
                mailSender.send(message);
            } catch (Exception e) {
                System.err.println("Could not send email. Is SMTP configured properly? Falling back to console OTP logging.");
            }
        }
    }
}
