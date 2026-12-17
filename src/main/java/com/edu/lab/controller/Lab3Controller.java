package com.edu.lab.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.edu.lab.dto.PackageSummary;
@Controller
@RequestMapping("/lab3")
public class Lab3Controller {
  // Dữ liệu mẫu mô phỏng từ DB CareerPathBooking
  private List<PackageSummary> samplePackages() {
    return List.of(
        new PackageSummary(1, "Tư vấn lộ trình Java Spring Boot 1-1", "Định hướng IT",
            new BigDecimal("350000"), 60, "ACTIVE", LocalDate.now().plusDays(2)),
        new PackageSummary(2, "Sửa CV & Phỏng vấn thử Intern/Fresher", "Review CV",
            new BigDecimal("250000"), 45, "LOW_SLOT", LocalDate.now().plusDays(1)),
        new PackageSummary(3, "Định hướng chuyên ngành AI & Dữ liệu", "Định hướng IT",
            new BigDecimal("500000"), 90, "ACTIVE", LocalDate.now().plusDays(5)),
        new PackageSummary(4, "Chiến lược vượt qua kỳ Bảo vệ ASM", "Học tập",
            new BigDecimal("150000"), 45, "CLOSED", LocalDate.now().minusDays(1)),
        new PackageSummary(5, "Luyện phỏng vấn Tiếng Anh chuyên ngành IT", "Kỹ năng",
            new BigDecimal("400000"), 60, "ACTIVE", LocalDate.now().plusDays(3)));
  }

  @GetMapping("/index")
  public String index(Model model) {
    List<PackageSummary> allPackages = samplePackages();
    // 1. Stream API: Sắp xếp giảm dần theo giá
    List<PackageSummary> sortedList = allPackages.stream()
        .sorted(Comparator.comparing(PackageSummary::price).reversed())
        .toList();

    long openCount = allPackages.stream()
        .filter(p -> !"CLOSED".equals(p.status()))
        .count();
    // Tính tổng học phí nếu đăng ký cả danh sách
    BigDecimal totalValue = allPackages.stream()
        .map(PackageSummary::price)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    model.addAttribute("packages", sortedList);
    model.addAttribute("openCount", openCount);
    model.addAttribute("totalValue", totalValue);
    model.addAttribute("today", LocalDate.now());
    return "lab3/index";
    /*
     * [5] Thymeleaf Engine (Xử lý qua 3 pha)
     * ├──► Pha 1 (Bốc nội dung): Đọc lab3/index.html, nhặt 2 thẻ <title> và <main>
     * ├──► Pha 2 (Ráp khung): Mở main-layout.html, thay thế (th:replace) 2 thẻ vừa
     * nhặt vào khung Header - Navbar - Footer
     * └──► Pha 3 (Đổ dữ liệu): Chạy th:each, th:switch, th:classappend, #numbers,
     * #temporals để điền dữ liệu từ Model
     * │
     * ▼
     * [6] Browser (Nhận HTML thuần túy — toàn bộ thuộc tính th:... đã bị xóa sạch)
     */
  }

}
