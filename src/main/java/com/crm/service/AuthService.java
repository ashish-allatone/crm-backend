package com.crm.service;

import com.crm.dto.LoginRequest;
import com.crm.entity.User;
import com.crm.repository.UserRepository;
import com.crm.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.crm.exception.InvalidCredentialsException;
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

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
    public String login(LoginRequest req) {

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        String role = user.getRoles().iterator().next().getName();

        return jwtUtil.generateToken(user.getUsername(), role);
    }
}
