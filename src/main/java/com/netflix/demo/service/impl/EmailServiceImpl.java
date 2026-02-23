package com.netflix.demo.service.impl;

import com.netflix.demo.exeception.EmailNotVerfiedExeception;
import com.netflix.demo.service.EmailService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

   @Value("${app.frontend.url.http://localhost:4200}")
    private String frontendUrl;

   @Value("${spring.mail.username}")
   private String fromEmail;

    @Override
    public void sendVerificationEmail(String toEmail,String token) {

        try {

            SimpleMailMessage  message =new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Netflix Clone - Verify your Email");
            final var verificationLink = frontendUrl + "/verify-email?token=" + token;

            String emailBody =
                    "Hi,\n\n" +
                            "Welcome to Netflix Clone!\n\n" +
                            "Please verify your email address by clicking the link below:\n\n" +
                            verificationLink + "\n\n" +
                            "This link will expire soon for security reasons.\n\n" +
                            "If you did not create an account, please ignore this email.\n\n" +
                            "Thanks & Regards,\n" +
                            "Netflix Clone Team";

            message.setText(emailBody);
            javaMailSender.send(message);
            log.info("Verification email send to {}",toEmail);

        }catch (Exception e){
            log.error("Failed to send verification email to {}: {}",toEmail ,e.getMessage(),e);

            throw new EmailNotVerfiedExeception("Failed to send to verification email ");
        }
    }

    @Override
    public void sendPasswordResetEmail(String email, String token) {
        try {
            SimpleMailMessage  message =new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Netflix Clone - Password Reset ");
          String resetLink = frontendUrl + "/reset-password?token=" + token;

            String emailBody =
                    "Hi,\n\n" +
                            "Welcome to Netflix Clone!\n\n" +
                            "Please verify your email address by clicking the link below:\n\n" +
                            resetLink + "\n\n" +
                            "This link will expire soon for security reasons.\n\n" +
                            "If you did not create an account, please ignore this email.\n\n" +
                            "Thanks & Regards,\n" +
                            "Netflix Clone Team";

            message.setText(emailBody);
            javaMailSender.send(message);
            log.info("password  reset  send to {}",email);

        }catch (Exception e){
            log.error("Failed to send password rest email to {}: {} ",email,e.getMessage(),e);
            throw new RuntimeException("Failed to send password reset email");
        }

    }
}
