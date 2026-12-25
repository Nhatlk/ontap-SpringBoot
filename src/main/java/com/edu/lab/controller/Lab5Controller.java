package com.edu.lab.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.edu.lab.service.BookingService;
import com.edu.lab.service.cart.CartService;
import com.edu.lab.service.cookie.CookieService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("lab5")
public class Lab5Controller {
  @Autowired
  private BookingService bookingService;
  @Autowired
  private CartService cartService;
  @Autowired
  private CookieService cookieService;

  @GetMapping("/index")
  public String index(Model model, HttpSession session) {
    String rememberedUser = cookieService.getValue("remember_uer");

    model.addAttribute("workshops", bookingService.getAllWorkshops());
    model.addAttribute("cartItems", cartService.getItems());
    model.addAttribute("cartCount", cartService.getTotalCount());
    model.addAttribute("cartTotal", cartService.getTotalAmount());
    model.addAttribute("rememberedUser", rememberedUser);
    model.addAttribute("currentUser", session.getAttribute("currentUser"));

    return "lab5/index";
  }

  @GetMapping("/cart/add/{id}")
  public String addToCart(@PathVariable("id") Integer id, RedirectAttributes ra) {
    int before = cartService.getTotalCount();
      cartService.add(id);
      int after = cartService.getTotalCount();

      if (after > before) {
          ra.addFlashAttribute("msg", "Đã thêm gói tư vấn #" + id + " vào danh sách chờ đặt lịch!");
      } else {
          ra.addFlashAttribute("msg", "Gói tư vấn #" + id + " đã có trong giỏ hoặc đã hết chỗ!");
      }
      return "redirect:/lab5/index";
  }

  @GetMapping("/cart/remove/{id}")
  public String removeFromCart(@PathVariable("id") Integer id) {
    cartService.remove(id);
    return "redirect:/lab5/index";
  }

  @GetMapping("/cart/clear")
  public String clearCart() {
    cartService.clear();
    return "redirect:/lab5/index";
  }

  // --- PHẦN 2: @Qualifier (GỌI BookingBeanService ĐĂNG KÝ TRỰC TIẾP) ---
  @PostMapping("/register/{id}")
  public String registerWorkshop(
      @PathVariable("id") Integer id,
      @RequestParam(defaultValue = "student@fpt.edu.vn") String email,
      RedirectAttributes ra) {
    String result = bookingService.registerWorkshop(id, email);
    cartService.add(id);
    ra.addFlashAttribute("notifyMsg", result);
    return "redirect:/lab5/index";
  }

  // --- PHẦN 3: COOKIE (Remember Me) & HttpSession (Đăng nhập) ---
  @PostMapping("/login")
  public String login(
      @RequestParam String username,
      @RequestParam(defaultValue = "false") boolean remember,
      HttpSession session,
      RedirectAttributes ra) {
    if (username == null || username.isBlank()) {
      ra.addFlashAttribute("msg", "Vui lòng nhập tên sinh viên / email!");
      return "redirect:/lab5/index";
    }
    String cleanUser = username.trim();
    session.setAttribute("currentUser", cleanUser);

    if (remember) {
      cookieService.add("remember_user", cleanUser, 24); // Lưu 24 giờ
    } else {
      cookieService.remove("remember_user");
    }
    ra.addFlashAttribute("msg", "Đăng nhập thành công với phiên Session của: " + cleanUser);
    return "redirect:/lab5/index";
  }

  @GetMapping("/logout")
  public String logout(HttpSession session, RedirectAttributes ra) {
    session.removeAttribute("currentUser");
    ra.addFlashAttribute("msg",
        "Đã đăng xuất (xóa khỏi HttpSession). Cookie Remember Me vẫn giữ nguyên nếu bạn đã tick.");
    return "redirect:/lab5/index";
  }
}
