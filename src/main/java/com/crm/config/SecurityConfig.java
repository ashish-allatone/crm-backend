package com.crm.config;

import com.crm.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; 
import org.springframework.security.crypto.password.PasswordEncoder;



@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter; // 🔥 ADD THIS

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers
                    .frameOptions(frame -> frame.disable()) // 🔥 IMPORTANT
                )
            .cors(cors -> {})
//            .authorizeHttpRequests(auth -> auth
//            		.requestMatchers("/auth/**").permitAll()
//            	    .requestMatchers("/insurances/file/**").permitAll()
//            	    .requestMatchers("/users").permitAll()		
//                .requestMatchers("/crm/auth/**").permitAll()   // ✅ login open
//                .requestMatchers("/crm/insurances/file/**").permitAll()
//                .requestMatchers("/crm/users").permitAll()  // register
//                .requestMatchers(
//                        "swagger-ui/**",
//                        "v3/api-docs/**",
//                        "swagger-ui.html"
//                    ).permitAll()
//                .requestMatchers(
//                	    "/crm/swagger-ui/**",
//                	    "/crm/v3/api-docs/**",
//                	    "/crm/swagger-ui.html"
//                	).permitAll()
//                .requestMatchers("/crm/users/**").authenticated()
//                .requestMatchers("/users/**").authenticated()
//                
//                .anyRequest().authenticated()
//            )
//            .authorizeHttpRequests(auth -> auth
//
//            	    // ✅ Public APIs
//            	    .requestMatchers("/crm/auth/**").permitAll()
//            	    .requestMatchers("/crm/insurances/file/**").permitAll()
//            	    .requestMatchers("/crm/users").permitAll()
//
//            	    // ✅ Swagger
//            	    .requestMatchers(
//            	        "/swagger-ui/**",
//            	        "/v3/api-docs/**",
//            	        "/swagger-ui.html",
//            	        "/crm/swagger-ui/**",
//            	        "/crm/v3/api-docs/**"
//            	    ).permitAll()
//
//            	    // ✅ Protected APIs
//            	    .requestMatchers("/crm/users/**").authenticated()
//
//            	    .anyRequest().authenticated()
//            	)

//            	    // ✅ Public APIs
//            	    .requestMatchers("/auth/**").permitAll()
//            	    .requestMatchers("/insurances/file/**").permitAll()
//            	    .requestMatchers("/users").permitAll()
//
//            	    // ✅ Swagger
//            	    .requestMatchers(
//            	        "/swagger-ui/**",
//            	        "/v3/api-docs/**",
//            	        "/swagger-ui.html"
//            	    ).permitAll()
//
//            	    // ✅ Protected APIs
//            	    .requestMatchers("/users/**").authenticated()
//
//            	    .anyRequest().authenticated()
//            	)
            .authorizeHttpRequests(auth -> auth

            	    // ✅ Public APIs
            		// For Swagger
            	    .requestMatchers("/auth/**").permitAll()
            	    .requestMatchers("/insurances/file/**").permitAll()
            	    .requestMatchers("/users").permitAll()
            	    //For FrontEnd application 
                  .requestMatchers("/crm/auth/**").permitAll()   // ✅ login open
                  .requestMatchers("/crm/insurances/file/**").permitAll()
                  .requestMatchers("/crm-api/insurances/file/**").permitAll()
                  .requestMatchers("/crm/users").permitAll()  // register
//                  .requestMatchers("/crm/dc/**").permitAll()
//                  .requestMatchers("/crm/tpa/**").permitAll()
                  

            	    // ✅ Swagger
            	    .requestMatchers(
            	        "/swagger-ui/**",
            	        "/v3/api-docs/**",
            	        "/crm/v3/api-docs/**",
            	        "/swagger-ui.html",
            	        "/crm-api/v3/api-docs"
            	    ).permitAll()

            	    // ✅ Protected APIs
            	    .requestMatchers("/users/**").authenticated()

            	    .anyRequest().authenticated()
            	)
            
            .addFilterBefore(jwtFilter,
                org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}