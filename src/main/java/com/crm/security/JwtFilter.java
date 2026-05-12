package com.crm.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

//@Component
//@RequiredArgsConstructor
//public class JwtFilter extends GenericFilter {
//
//    private final JwtUtil jwtUtil;
//
//    @Override
//    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
//            throws IOException, ServletException {
//
//        HttpServletRequest req = (HttpServletRequest) request;
//
//        String header = req.getHeader("Authorization");
//
//        if (header != null && header.startsWith("Bearer ")) {
//
//            String token = header.substring(7);
//
//            String username = jwtUtil.extractUsername(token);
//
//            // 🔥 FIX HERE
//            String role = jwtUtil.extractRole(token);
//
//            UsernamePasswordAuthenticationToken auth =
//                    new UsernamePasswordAuthenticationToken(
//                        username,
//                        null,
//                        List.of(new SimpleGrantedAuthority(role)) // 🔥 IMPORTANT
//                    );
//
//            SecurityContextHolder.getContext().setAuthentication(auth);
//        }
//
//        chain.doFilter(request, response);
//    }
//}
@Component
@RequiredArgsConstructor
public class JwtFilter extends GenericFilter {

    private final JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI();

        // ✅ 1. PUBLIC APIs SKIP
//        if (path.startsWith("/auth") ||
//            path.startsWith("/v3/api-docs") ||
//            path.startsWith("/swagger-ui")) {
//        if (path.startsWith("/crm/auth") ||
//        	    path.startsWith("/v3/api-docs") ||
//        	    path.startsWith("/swagger-ui") ||
//        	    path.startsWith("/crm/swagger-ui")) {
        if (path.startsWith("/auth") ||
        	    path.startsWith("/v3/api-docs") ||
        	    path.startsWith("/swagger-ui")) {

            chain.doFilter(request, response);
            return;
        }

        String header = req.getHeader("Authorization");

        // ✅ 2. No token → continue (Spring Security decide karega)
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            String token = header.substring(7);

            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            List.of(new SimpleGrantedAuthority(role))
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (Exception e) {
            // ❌ Invalid token → clear context
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}