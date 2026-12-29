package com.edu.lab.controller;


import com.edu.lab.entity.Account;
import com.edu.lab.repo.AccountRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/lab8")
public class Lab8AuthController {

    private final AccountRepo accountRepo;

    public Lab8AuthController(AccountRepo accountRepo) {
        this.accountRepo = accountRepo;
    }

    @GetMapping("/auth/login")
    public String loginForm(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "lab8/login";
    }

    @PostMapping("/auth/login")
    public String loginSubmit(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes ra) {

        Account acc = accountRepo.findByUsername(username.trim()).orElse(null);

        if (acc == null || !acc.getPassword().equals(password)) {
            ra.addFlashAttribute("error", "Sai tên đăng nhập hoặc mật khẩu!");
            return "redirect:/lab8/auth/login";
        }
        if (!Boolean.TRUE.equals(acc.getActive())) {
            ra.addFlashAttribute("error", "Tài khoản '" + acc.getUsername() + "' đã bị khóa (active = 0)!");
            return "redirect:/lab8/auth/login";
        }

        session.setAttribute("currentUser", acc);

        // Nếu trước đó bị AuthInterceptor chặn, quay lại đúng trang họ định vào
        String securityUri = (String) session.getAttribute("securityUri");
        if (securityUri != null) {
            session.removeAttribute("securityUri");
            return "redirect:" + securityUri;
        }

        ra.addFlashAttribute("msg", "Đăng nhập thành công với vai trò: " + acc.getRole());
        return "redirect:/lab8/auth/login";
    }

    @GetMapping("/auth/logout")
    public String logout(HttpSession session, RedirectAttributes ra) {
        session.removeAttribute("currentUser");
        session.removeAttribute("securityUri");
        ra.addFlashAttribute("msg", "Đã đăng xuất thành công!");
        return "redirect:/lab8/auth/login";
    }

    // 2 trang được bảo vệ bởi AuthInterceptor
    @GetMapping("/admin/dashboard")
    public String adminPage(Model model) {
        model.addAttribute("areaName", "Khu vực QUẢN TRỊ (ADMIN ONLY)");
        model.addAttribute("badgeClass", "bg-danger");
        return "lab8/protected";
    }

    @GetMapping("/consultant/schedule")
    public String consultantPage(Model model) {
        model.addAttribute("areaName", "Khu vực CHUYÊN VIÊN (CONSULTANT / ADMIN)");
        model.addAttribute("badgeClass", "bg-warning text-dark");
        return "lab8/protected";
    }
}
