package com.bank.notification.service;

import com.bank.account.entity.AccountEntity;
import com.bank.account.repository.AccountRepository;
import com.bank.customer.entity.CustomerEntity;
import com.bank.customer.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JavaMailSender mailSender;

    public boolean sendAccountDetailsEmail(String accountId) {
        try {
            logger.info("Fetching account details for accountId: {}", accountId);
            AccountEntity account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found"));

            logger.info("Fetching customer details for customerId: {}", account.getCustomerId());
            CustomerEntity customer = customerRepository.findById(account.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

            String accountHolderName = buildFullName(
                    customer.getFirstName(),
                    customer.getMiddleName(),
                    customer.getLastName()
            );

            String email = customer.getEmail();
            logger.info("Preparing email to be sent to: {}", email);

            String subject = "Welcome to DFCL Bank - Your New Account Details are here!";
            String htmlContent =
            	    "<div style=\"background: linear-gradient(90deg, #FFD3AC 20%, #FF8600 100%); padding: 30px; border-radius: 15px; font-family: 'Segoe UI', Arial, sans-serif; color: #212b36;\">"
            	  + "  <div style=\"background: #fff; padding: 24px; border-radius: 10px; box-shadow: 0 3px 12px rgba(20,60,180,0.07);\">"
            	  + "    <h2 style=\"color: #1e88e5; margin-top:0\">Dear " + accountHolderName + ",</h2>"
            	  + "    <p style=\"color: #555;font-size:16px;\">We're excited to welcome you to <b style='color:#e91e63'>DFCL Bank</b>! Below are your account details:</p>"
            	  + "    <table style=\"width:100%; border-radius:8px; border-collapse: separate; border-spacing: 0; box-shadow: 0 0 8px #cfd8dc; margin: 20px 0;\">"
            	  + "      <tr style='background: #f5f5f5;'><td style='padding:12px;color:#5c6bc0;'>Customer ID</td><td style='padding:12px; font-weight:bold; color:#1565c0;'>" + account.getCustomerId() + "</td></tr>"
            	  + "      <tr style='background: #e3f2fd;'><td style='padding:12px;color:#5c6bc0;'>Account ID</td><td style='padding:12px; font-weight:bold; color:#1565c0;'>" + account.getAccountId() + "</td></tr>"
            	  + "      <tr style='background: #f5f5f5;'><td style='padding:12px;color:#5c6bc0;'>Account Type</td><td style='padding:12px; font-weight:bold; color:#43a047;'>" + account.getAccountType() + "</td></tr>"
            	  + "      <tr style='background: #e3f2fd;'><td style='padding:12px;color:#5c6bc0;'>Branch Name</td><td style='padding:12px; font-weight:bold; color:#00897b;'>" + account.getBranchName() + "</td></tr>"
            	  + "      <tr style='background: #f5f5f5;'><td style='padding:12px;color:#5c6bc0;'>IFSC Code</td><td style='padding:12px; font-weight:bold; color:#d84315;'>" + account.getIfscCode() + "</td></tr>"
            	  + "    </table>"
            	  + "    <p style=\"font-size:16px; color:#222;\">Thank you for banking with us.<br><span style='color:#1e88e5;font-weight:bold;'>DFCL Bank Team</span></p>"
            	  + "  </div>"
            	  + "</div>";

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(mimeMessage);

            logger.info("Email sent successfully to {}", email);
            return true;

        } catch (IllegalArgumentException e) {
            logger.error("Entity not found error: {}", e.getMessage());
        } catch (Exception e) {
            logger.error("Exception while sending email: ", e);
        }

        return false;
    }

    private String buildFullName(String first, String middle, String last) {
        StringBuilder sb = new StringBuilder();
        if (first != null && !first.isEmpty()) sb.append(first).append(" ");
        if (middle != null && !middle.isEmpty()) sb.append(middle).append(" ");
        if (last != null && !last.isEmpty()) sb.append(last);
        return sb.toString().trim();
    }
}
