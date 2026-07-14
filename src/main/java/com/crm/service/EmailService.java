package com.crm.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromMail;

    public void sendOtpEmail(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromMail);
        message.setTo(toEmail);
        message.setSubject("HealnCare CRM - Login OTP");

        message.setText(
                "Dear User,\n\n"
                + "Your One-Time Password (OTP) for HealnCare CRM login is:\n\n"
                + otp
                + "\n\nThis OTP is valid for 5 minutes."
                + "\nPlease do not share this OTP with anyone."
                + "\n\nRegards,\nHealnCare Team");

        mailSender.send(message);
    }

}
