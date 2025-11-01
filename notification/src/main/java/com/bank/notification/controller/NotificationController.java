package com.bank.notification.controller;

import com.bank.notification.model.AccountDetailsModel;
import com.bank.notification.model.OtpRequest;
import com.bank.notification.model.OtpVerify;
import com.bank.notification.service.NotificationService;
import com.bank.notification.service.OtpService;

import jakarta.mail.MessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bank/notification")
public class NotificationController {

    @Autowired
    private OtpService otpService;
    
    @Autowired
    private NotificationService notificationService;

    @PostMapping("/sendOtp")
    public ResponseEntity<String> sendOtp(@RequestBody OtpRequest request) {
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        
        String response = otpService.sendOtp(request.getEmail());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verifyOtp")
    public ResponseEntity<String> verifyOtp(@RequestBody OtpVerify request) {
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        
        if (request.getOtp() == null || request.getOtp().isEmpty()) {
            return ResponseEntity.badRequest().body("OTP is required");
        }
        
        String response = otpService.verifyOtp(request.getEmail(), request.getOtp());
        
        if (response.contains("successfully")) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    @PostMapping("/accountDetailsNotifier")
    public ResponseEntity<String> welcome(@RequestBody AccountDetailsModel request) {
        try {
            notificationService.sendAccountDetailsOnEmail(request);
            return ResponseEntity.ok("Welcome Email is Sent");
        } catch (MessagingException e) {
            return ResponseEntity.status(500).body("Failed to send email: " + e.getMessage());
        }
    }
}
