package com.edu.lab.interceptor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.edu.lab.entity.Account;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class LogInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Long start = (Long) request.getAttribute("startTime");
        long elapsed = (start != null) ? (System.currentTimeMillis() - start) : 0;

        HttpSession session = request.getSession(false);
        Account user = (session != null) ? (Account) session.getAttribute("currentUser") : null;
        String actor = (user != null) ? user.getUsername() + " (" + user.getRole() + ")" : "Guest";
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        System.out.printf("📌 [LOG %s] %s %s | User: %s | Status: %d | %d ms%n",
                time, request.getMethod(), request.getRequestURI(), actor, response.getStatus(), elapsed);
    }
}
