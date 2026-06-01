package com.crm.controller.auth;

import com.crm.dto.LoginRequest;
import com.crm.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) {
        return authService.login(req);
    }
}