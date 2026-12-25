package com.edu.lab.service.cookie;

import java.util.Arrays;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class CookieService {
  @Autowired
  private HttpServletRequest req;
  @Autowired
  private HttpServletResponse resp;

  public Optional<Cookie> get(String name){
    Cookie[] cookies = req.getCookies();
    //NOTE-ARRAY-LIST
    // NOTE  get cookies trả về 1 array nguyên thủy không phải List or Collection chỉ có hàm length()
    // NOTE Để khắc phục, thư viện chuẩn java.util.Arrays cung cấp phương thức tĩnh Arrays.stream(T[] array) đóng vai trò như một cầu nối nhận vào mảng cookies và trả ra một Stream<Cookie>. Khi đã có Stream<Cookie> rồi, bạn mới nối tiếp được các hàm xử lý luồng như .filter(...) và .findFirst().
    if(cookies == null) return Optional.empty();
    return Arrays.stream(cookies)
                        .filter(c -> c.getName().equals(name))
                        .findFirst();
                        
  }

  public String getValue(String name){
    return  get(name).map(Cookie::getValue).orElse("");
  }
  public Cookie add(String name, String value, int maxAge){
    Cookie cookie = new Cookie(name, value);
    cookie.setMaxAge(maxAge);
    cookie.setHttpOnly(true);
    cookie.setAttribute("SameSite", "lax");
    resp.addCookie(cookie);
    return cookie;
  }

  public void remove(String name){
    add(name,"",0);
  }
}
