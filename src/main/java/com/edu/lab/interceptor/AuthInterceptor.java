package com.edu.lab.interceptor;

import com.edu.lab.entity.Account;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession();
        Account user = (Account) session.getAttribute("currentUser");

        // 1. Chưa đăng nhập -> Lưu URL gốc và đẩy về trang Login
        if (user == null) {
            session.setAttribute("securityUri", uri);
            String msg = URLEncoder.encode("Vui lòng đăng nhập để truy cập " + uri, StandardCharsets.UTF_8);
            response.sendRedirect("/lab8/auth/login?error=" + msg);
            return false; // Ngắt luồng, không cho vào Controller
        }

        // 2. Khu vực /lab8/admin/** chỉ cho ADMIN
        if (uri.startsWith("/lab8/admin") && !user.isAdmin()) {
            String msg = URLEncoder.encode("Từ chối truy cập! Khu vực này chỉ dành cho ADMIN.", StandardCharsets.UTF_8);
            response.sendRedirect("/lab8/auth/login?error=" + msg);
            return false;
        }

        // 3. Khu vực /lab8/consultant/** cho CONSULTANT hoặc ADMIN
        if (uri.startsWith("/lab8/consultant") && !user.isConsultant() && !user.isAdmin()) {
            String msg = URLEncoder.encode("Từ chối truy cập! Khu vực này dành cho CONSULTANT hoặc ADMIN.", StandardCharsets.UTF_8);
            response.sendRedirect("/lab8/auth/login?error=" + msg);
            return false;
        }

        return true; // Hợp lệ -> cho phép đi tiếp vào Controller
    }
} 
  

