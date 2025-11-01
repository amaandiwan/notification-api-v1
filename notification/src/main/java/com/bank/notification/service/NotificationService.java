package com.bank.notification.service;

import com.bank.customer.entity.CustomerEntity;
import com.bank.notification.model.AccountDetailsModel;
import com.bank.notification.repository.CustomerRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private CustomerRepository customerRepository;

    @Value("${spring.mail.username}")
    private String fromAddress;

    public void sendAccountDetailsOnEmail(AccountDetailsModel model) throws MessagingException {
        // Fetch customer email based on customerId
        Optional<CustomerEntity> customerOpt = customerRepository.findById(model.getCustomerId());

        if (customerOpt.isEmpty()) {
            throw new MessagingException("Customer email not found for customerId: " + model.getCustomerId());
        }

        String toEmail = customerOpt.get().getEmail();

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromAddress);
        helper.setTo(toEmail);
        helper.setSubject("Your Account Details is here, Welcome to DFCL Bank");

        String htmlContent = """
            <html>
            <body>
                <h2>Welcome to DFCL Bank!</h2>
                <p>Dear Customer,</p>
                <p>Your account has been successfully created. Here are your account details:</p>
                <table border='1' cellpadding='5' cellspacing='0' style='border-collapse: collapse;'>
                    <tr><th>Customer ID</th><td>%s</td></tr>
                    <tr><th>Account ID</th><td>%s</td></tr>
                    <tr><th>Account Type</th><td>%s</td></tr>
                    <tr><th>Branch Name</th><td>%s</td></tr>
                    <tr><th>IFSC Code</th><td>%s</td></tr>
                </table>
                <p>Thank you for choosing DFCL Bank.</p>
                <p>Sincerely,<br/>DFCL Bank Team</p>
            </body>
            </html>
            """.formatted(
                model.getCustomerId(),
                model.getAccountId(),
                model.getAccountType(),
                model.getBranchName(),
                model.getIfsccode()
            );

        helper.setText(htmlContent, true);
        mailSender.send(helper.getMimeMessage());
    }
}
