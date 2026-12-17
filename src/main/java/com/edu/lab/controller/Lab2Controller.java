package com.edu.lab.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.edu.lab.dto.PackageFilterForm;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/lab2")
public class Lab2Controller {
  private void logRequestInfo(Model model, HttpServletRequest req , String handlerName,String detail){
    model.addAttribute("httpMethod", req.getMethod());
    model.addAttribute("requestUri", req.getRequestURI());
    model.addAttribute("handlerName", handlerName);
    model.addAttribute("resultDetail", detail);
  }
  @GetMapping("/index")
  public String getMethodName(Model model, HttpServletRequest req) {
    model.addAttribute("filterForm", new PackageFilterForm(null, null, null));
    logRequestInfo(model, req, "index()", "mo trang dieu huong lab2");
    return "lab2/index";
  }
  // 2. BÀI 1 & 2: ĐỌC THAM SỐ TRÊN ĐƯỜNG DẪN (@PathVariable)
  @GetMapping("/category/{id}")
  public String filterByCategory(@PathVariable("id") Integer categoryId
                                ,Model model,
                                HttpServletRequest req) {
      model.addAttribute("filterForm" , new PackageFilterForm(null, categoryId, null));
      logRequestInfo(model, req, "filterByCategory(@PathVariable", "Đã lọc gói tư vấ theo mã loại " + categoryId);
                                  return "lab2/index";
  }

  // 3. BÀI 2: ĐỌC QUERY STRING (@RequestParam) + JAVA OPTIONAL
  @GetMapping("/search")
  public  String searchByKeyword(@RequestParam(value = "keyword" , required = false) String keyword
                                , Model model
                                ,HttpServletRequest req){
      //use Optional thay cho if
      String cleanKeyword = Optional.ofNullable(keyword)
                          .map(String::trim)
                          .filter(s -> !s.isEmpty())
                          .orElse(" Tất cả các gói ko nhậnt từ khóa");
      model.addAttribute("filterForm", new PackageFilterForm(cleanKeyword, null, null));
      logRequestInfo(model,req,"searchByKeyword(@RequestParam)", "từ khóa tìm kiếm(Query String) = " + cleanKeyword);
                                  return "lab2/index";
  }
  // 4. BÀI 3 & 4: NHẬN DỮ LIỆU FORM BẰNG POST VÀO JAVA RECORD
  @PostMapping("/filter")
  public String filterPackages(@ModelAttribute("filterForm") PackageFilterForm form
                            ,Model model
                            ,HttpServletRequest req) {
      String detail = form.hasAnyFilter() ? "dữ liệu bind vào record: " + form.toString() : "người dùng bấm lọc nhưng để trống tất cả !";
      logRequestInfo(model, req, "filterPackages(@PostMapping + record", detail);
      return "lab2/index";
  }

  // 5. BÀI 5: PHÂN BIỆT FORWARD VS REDIRECT
  @GetMapping("/test-forward")
  public String testForward(Model model) {
    model.addAttribute("navMessage", " đây là data từ forword (Giữ nguyên 1 Request & giữ nguyên URL /lab2/test-forward)") ; 
    return "forward:/lab2/index";
  }
  @GetMapping("/test-redirect")
    public String testRedirect(Model model, RedirectAttributes redirectAttributes) {
        // Dòng dưới đây SẼ BỊ MẤT sau khi redirect vì trình duyệt tạo request mới:
        model.addAttribute("navMessage", "Dòng này sẽ không bao giờ hiện!");
        
        // Phải dùng addFlashAttribute để gửi dữ liệu sống sót qua 1 lần redirect:
        redirectAttributes.addFlashAttribute("flashMessage",
                "Đây là dữ liệu từ REDIRECT + FlashAttribute (URL đổi về /lab2/index, dữ liệu tự xóa sau khi F5)");
        return "redirect:/lab2/index";
    }
  

}
