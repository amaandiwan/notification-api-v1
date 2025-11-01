package com.bank.notification.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OtpService {

    @Autowired
    private JavaMailSender mailSender;

    // Store OTP with email as key and expiry time
    private Map<String, OtpData> otpStorage = new HashMap<>();
    
    private static final int OTP_EXPIRY_MINUTES = 5;

    public String sendOtp(String email) {
        try {
            // Generate 6-digit OTP
            String otp = String.format("%06d", new Random().nextInt(999999));

            // Send email
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Your OTP for Identity Verification");
            message.setText("Your OTP is: " + otp + "\n\nThis OTP will expire in " + OTP_EXPIRY_MINUTES + " minutes.");
            
            mailSender.send(message);

            // Store OTP with expiry time
            otpStorage.put(email, new OtpData(otp, LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)));

            return "OTP sent successfully to " + email;
        } catch (Exception e) {
            return "Failed to send OTP: " + e.getMessage();
        }
    }

    public String verifyOtp(String email, String enteredOtp) {
        if (!otpStorage.containsKey(email)) {
            return "No OTP found for this email. Please request a new OTP.";
        }

        OtpData otpData = otpStorage.get(email);

        // Check if OTP expired
        if (LocalDateTime.now().isAfter(otpData.getExpiryTime())) {
            otpStorage.remove(email);
            return "OTP has expired. Please request a new OTP.";
        }

        // Verify OTP
        if (otpData.getOtp().equals(enteredOtp)) {
            otpStorage.remove(email);
            return "OTP verified successfully!";
        } else {
            return "Invalid OTP. Please try again.";
        }
    }

    // Inner class to store OTP with expiry time
    private static class OtpData {
        private String otp;
        private LocalDateTime expiryTime;

        public OtpData(String otp, LocalDateTime expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }

        public String getOtp() {
            return otp;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }
    }
}
