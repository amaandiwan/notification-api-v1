package com.bank.notification.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.notification.model.AccountNotificationModel;
import com.bank.notification.service.NotificationService;

@RestController
@RequestMapping("/bank/notification")
public class NotificationController {
	
	@Autowired
    private NotificationService notificationService;

    @PostMapping("/emailAccountDetails")
    public ResponseEntity<String> emailAccountDetails(@RequestBody AccountNotificationModel request) {
        boolean sent = notificationService.sendAccountDetailsEmail(request.getAccountId());
        if (sent) {
            return ResponseEntity.ok("Email sent successfully.");
        } else {
            return ResponseEntity.status(500).body("Failed to send email.");
        }
    }
}
