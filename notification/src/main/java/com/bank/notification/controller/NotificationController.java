package com.bank.notification.controller;

import com.bank.common_domain.model.AccountNotificationModel;
import com.bank.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bank/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/emailAccountDetails")
    public ResponseEntity<?> emailAccountDetails(@RequestBody AccountNotificationModel request) {
        var response = notificationService.sendAccountDetailsEmail(request);
        return ResponseEntity.status(response.getStatusCode())
                .body(response);
    }

    @PostMapping("/emailUpdatedAccountDetails")
    public ResponseEntity<?> emailUpdatedAccountDetails(@RequestBody AccountNotificationModel request) {
        var response = notificationService.sendUpdatedAccountDetailsEmail(request);
        return ResponseEntity.status(response.getStatusCode())
                .body(response);
    }

    @PostMapping("/emailDeletedAccount")
    public ResponseEntity<?> emailDeletedAccount(@RequestBody AccountNotificationModel request) {
        var response = notificationService.sendDeletedAccountEmail(request);
        return ResponseEntity.status(response.getStatusCode())
                .body(response);
    }
}
