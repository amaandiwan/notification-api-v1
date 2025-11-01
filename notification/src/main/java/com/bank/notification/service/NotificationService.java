package com.bank.notification.service;

import com.bank.account.entity.AccountEntity;
import com.bank.account.repository.AccountRepository;
import com.bank.customer.entity.CustomerEntity;
import com.bank.customer.repository.CustomerRepository;
import com.bank.notification.model.AccountNotificationModel;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    public ResponseEntity<Map<String,Object>> sendAccountDetailsEmail(AccountNotificationModel request) {
        try {
            AccountEntity account = accountRepository.findById(request.getAccountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            CustomerEntity customer = customerRepository.findById(account.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

            String accountHolderName = buildFullName(customer.getFirstName(), customer.getMiddleName(), customer.getLastName());

            Context ctx = new Context();
            ctx.setVariable("fullName", accountHolderName);
            ctx.setVariable("account", account);
            ctx.setVariable("bankName", "DFCL Bank");

            String htmlContent = templateEngine.process("account-details", ctx);

            sendEmail(customer.getEmail(), "Welcome to DFCL Bank - Your New Account Details", htmlContent);

            return buildSuccessResponse("Email sent successfully to customer " + accountHolderName);

        } catch (Exception ex) {
            logger.error("Failed to send account details email: ", ex);
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send email", ex.getMessage());
        }
    }

    public ResponseEntity<Map<String,Object>> sendUpdatedAccountDetailsEmail(AccountNotificationModel request) {
        try {
            AccountEntity account = accountRepository.findById(request.getAccountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            CustomerEntity customer = customerRepository.findById(account.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

            String accountHolderName = buildFullName(customer.getFirstName(), customer.getMiddleName(), customer.getLastName());

            Context ctx = new Context();
            ctx.setVariable("fullName", accountHolderName);
            ctx.setVariable("updatedData", request);
            ctx.setVariable("bankName", "DFCL Bank");

            String htmlContent = templateEngine.process("account-updated", ctx);

            sendEmail(customer.getEmail(), "DFCL Bank - Your Account Has Been Updated", htmlContent);

            return buildSuccessResponse("Update email sent successfully to customer " + accountHolderName);

        } catch (Exception ex) {
            logger.error("Failed to send updated account details email: ", ex);
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send email", ex.getMessage());
        }
    }

    public ResponseEntity<Map<String,Object>> sendDeletedAccountEmail(AccountNotificationModel request) {
        try {
            AccountEntity account = accountRepository.findById(request.getAccountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));
            CustomerEntity customer = customerRepository.findById(account.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

            String accountHolderName = buildFullName(customer.getFirstName(), customer.getMiddleName(), customer.getLastName());

            Context ctx = new Context();
            ctx.setVariable("fullName", accountHolderName);
            ctx.setVariable("accountId", account.getAccountId());
            ctx.setVariable("bankName", "DFCL Bank");

            String htmlContent = templateEngine.process("account-deleted", ctx);

            sendEmail(customer.getEmail(), "Your Account with DFCL has been closed", htmlContent);

            return buildSuccessResponse("Account deletion email sent successfully to customer " + accountHolderName);

        } catch (Exception ex) {
            logger.error("Failed to send account deletion email: ", ex);
            return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send email", ex.getMessage());
        }
    }

    private void sendEmail(String to, String subject, String htmlContent) throws Exception {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        mailSender.send(mimeMessage);
        logger.info("Email sent to {}", to);
    }

    private String buildFullName(String first, String middle, String last) {
        StringBuilder sb = new StringBuilder();
        if (first != null && !first.isEmpty()) sb.append(first).append(' ');
        if (middle != null && !middle.isEmpty()) sb.append(middle).append(' ');
        if (last != null && !last.isEmpty()) sb.append(last);
        return sb.toString().trim();
    }

    private ResponseEntity<Map<String,Object>> buildSuccessResponse(String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        body.put("code", "SUCCESS");
        return ResponseEntity.ok(body);
    }

    private ResponseEntity<Map<String,Object>> buildErrorResponse(HttpStatus status, String title, String detail) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("status", status.value());
        errorDetails.put("title", title);
        errorDetails.put("detail", detail);

        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("error", errorDetails);

        return new ResponseEntity<>(errorBody, status);
    }
}
