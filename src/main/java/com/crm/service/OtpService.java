package com.crm.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.crm.entity.LoginOtp;
import com.crm.entity.User;
import com.crm.exception.InvalidOtpException;
import com.crm.exception.OtpAlreadyUsedException;
import com.crm.exception.OtpCooldownException;
import com.crm.exception.OtpExpiredException;
import com.crm.exception.OtpLockedException;
import com.crm.exception.OtpNotFoundException;
import com.crm.repository.LoginOtpRepository;

import lombok.RequiredArgsConstructor;
import java.security.SecureRandom;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final LoginOtpRepository otpRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 30;
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    // Generate and Send OTP
    @Transactional
    public void generateAndSendOtp(User user) {
    	
    	 if (user.getEmail() == null || user.getEmail().isBlank()) {
    	        throw new RuntimeException(
    	                "Email address is not configured for this user.");
    	    }

//        Optional<LoginOtp> optional = otpRepository.findTopByUserOrderByCreatedAtDesc(user);
    	 Optional<LoginOtp> optional =
    			 otpRepository.findByUser(user);
    	 
        // Resend Cooldown
        if (optional.isPresent()) {

            LoginOtp lastOtp = optional.get();

//            if (lastOtp.getLastSentTime().plusSeconds(RESEND_COOLDOWN_SECONDS)
//                    .isAfter(LocalDateTime.now())) {
//
//                throw new OtpCooldownException(
//                        "Please wait 30 seconds before requesting another OTP.");
//            }
            if (!Boolean.TRUE.equals(lastOtp.getUsed())
                    && lastOtp.getLastSentTime()
                            .plusSeconds(RESEND_COOLDOWN_SECONDS)
                            .isAfter(LocalDateTime.now())) {

                throw new OtpCooldownException(
                        "Please wait 30 seconds before requesting another OTP.");
            }
        }
        
//        otpRepository.deleteByUser(user);

        String otp = String.format("%06d", RANDOM.nextInt(1000000));

//        LoginOtp loginOtp = new LoginOtp();
        LoginOtp loginOtp = optional.orElse(new LoginOtp());

        loginOtp.setUser(user);

        // Store Hashed OTP
        loginOtp.setOtp(passwordEncoder.encode(otp));

        if(loginOtp.getId()==null){
            loginOtp.setCreatedAt(LocalDateTime.now());
        }

        loginOtp.setLastSentTime(LocalDateTime.now());

        loginOtp.setExpiryTime(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));

        loginOtp.setAttempts(0);

        loginOtp.setUsed(false);

        otpRepository.save(loginOtp);

        try {
            emailService.sendOtpEmail(user.getEmail(), otp);
        } catch (Exception ex) {
            throw new RuntimeException("Unable to send OTP email. Please try again.");
        }

    }
    
    public void verifyOtp(User user, String enteredOtp) {

//        LoginOtp loginOtp = otpRepository.findTopByUserOrderByCreatedAtDesc(user)
//        		.orElseThrow(() -> new OtpNotFoundException("No OTP found. Please login again."));
    	LoginOtp loginOtp = otpRepository.findByUser(user)
    	        .orElseThrow(() -> new OtpNotFoundException("No OTP found. Please login again."));

        // Already used
        if (Boolean.TRUE.equals(loginOtp.getUsed())) {
            throw new OtpAlreadyUsedException("OTP has already been used.");
        }

        // Expired
        if (loginOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
        	throw new OtpExpiredException("OTP has expired.");
        }

        // Locked
        if (loginOtp.getLockedUntil() != null &&
                loginOtp.getLockedUntil().isAfter(LocalDateTime.now())) {

            throw new OtpLockedException("Too many wrong attempts. Please try again after 5 minutes.");
        }

        // Wrong OTP
        if (!passwordEncoder.matches(enteredOtp, loginOtp.getOtp())) {

            loginOtp.setAttempts(loginOtp.getAttempts() + 1);

            if (loginOtp.getAttempts() >= MAX_ATTEMPTS) {

                loginOtp.setLockedUntil(LocalDateTime.now().plusMinutes(5));
            }

            otpRepository.save(loginOtp);

            throw new InvalidOtpException("Invalid OTP");
        }

        // Success

        loginOtp.setUsed(true);
        loginOtp.setExpiryTime(LocalDateTime.now());
        loginOtp.setAttempts(0);
        loginOtp.setLockedUntil(null);

        otpRepository.save(loginOtp);

    }

}
