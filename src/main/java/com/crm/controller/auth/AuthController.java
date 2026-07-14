package com.crm.controller.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.dto.LoginRequest;
import com.crm.dto.LoginResponse;
import com.crm.dto.ResendOtpRequest;
import com.crm.dto.VerifyOtpRequest;
import com.crm.service.AuthService;
import com.crm.service.EmailService;

import lombok.RequiredArgsConstructor;

//For Application FrontEnd Login controller
//@RestController
//@RequestMapping("crm/auth")
//@RequiredArgsConstructor
//@CrossOrigin(origins = "http://localhost:3000")
//public class AuthController {
//
//    private final AuthService authService;
//
//    @PostMapping("/login")
//    public String login(@RequestBody LoginRequest req) {
//        return authService.login(req);
//    }
//}

//For Swagger Login controller
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;

//    @PostMapping("/login")
//    public String login(@RequestBody LoginRequest req) {
//        return authService.login(req);
//    }
    
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        return authService.login(req);
    }
    
    @PostMapping("/verify-otp")
    public LoginResponse verifyOtp(
            @RequestBody VerifyOtpRequest request) {

        return authService.verifyOtp(request);

    }
    
    @PostMapping("/resend-otp")
    public LoginResponse resendOtp(
            @RequestBody ResendOtpRequest request) {

        return authService.resendOtp(request);

    }
    
//    @GetMapping("/test-mail")
//    public String testMail() {
//
//        emailService.sendOtpEmail(
//                "ssitzas@gmail.com",
//                "123456"
//        );
//
//        return "Mail Sent Successfully";
//    }
    
}