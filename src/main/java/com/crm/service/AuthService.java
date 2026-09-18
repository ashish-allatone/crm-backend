package com.crm.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.crm.dto.LoginRequest;
import com.crm.dto.LoginResponse;
import com.crm.dto.ResendOtpRequest;
import com.crm.dto.VerifyOtpRequest;
import com.crm.entity.User;
import com.crm.exception.InvalidCredentialsException;
import com.crm.repository.UserRepository;
import com.crm.security.JwtUtil;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OtpService otpService;

//    public String login(LoginRequest req) {
//
//        User user = userRepository.findByUsername(req.getUsername())
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
//            throw new RuntimeException("Invalid password");
//        }
//
//        String role = user.getRoles().iterator().next().getName();
//
//        return jwtUtil.generateToken(user.getUsername(), role);
//    }
    
    
    
//    public String login(LoginRequest req) {
//
//        User user = userRepository.findByUsername(req.getUsername())
//                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));
//
//        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
//            throw new InvalidCredentialsException("Invalid username or password");
//        }
//
//        String role = user.getRoles().iterator().next().getName();
//
//        return jwtUtil.generateToken(user.getUsername(), role);
//    }
    
//    public LoginResponse login(LoginRequest req) {
//
//        User user = userRepository.findByUsername(req.getUsername())
//                .orElseThrow(() ->
//                        new InvalidCredentialsException("Invalid username or password"));
//
//        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
//            throw new InvalidCredentialsException("Invalid username or password");
//        }
//
//        otpService.generateAndSendOtp(user);
//
//        return new LoginResponse(
//                true,
//                true,
//                "OTP has been sent to your registered email.",
//                null
//        );
//
//    }
    public LoginResponse login(LoginRequest req) {

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid username or password"));

        // Validate password
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        // Get user role
        String role = user.getRoles().iterator().next().getName();

        // =========================================================
        // BAJAJ LIFE INSURANCE LIMITED
        // OTP NOT REQUIRED
        // =========================================================

        if (user.getOrganization() != null
                && "Bajaj Life Insurance Limited"
                        .equalsIgnoreCase(user.getOrganization().getOrganizationName())) {

            String token = jwtUtil.generateToken(
                    user.getUsername(),
                    role
            );

            return new LoginResponse(
                    true,
                    false,
                    "Login Successful",
                    token
            );
        }

        // =========================================================
        // ALL OTHER ORGANIZATIONS
        // OTP REQUIRED
        // =========================================================

        otpService.generateAndSendOtp(user);

        return new LoginResponse(
                true,
                true,
                "OTP has been sent to your registered email.",
                null
        );
    }
    
    public LoginResponse verifyOtp(VerifyOtpRequest req) {

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid User"));

        otpService.verifyOtp(user, req.getOtp());

        String role = user.getRoles().iterator().next().getName();

        String token = jwtUtil.generateToken(user.getUsername(), role);

        return new LoginResponse(
                true,
                false,
                "Login Successful",
                token
        );

    }
    
    public LoginResponse resendOtp(ResendOtpRequest req) {

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() ->
                        new InvalidCredentialsException("User not found"));

        otpService.generateAndSendOtp(user);

        return new LoginResponse(
                true,
                true,
                "OTP sent successfully.",
                null
        );

    }
}
