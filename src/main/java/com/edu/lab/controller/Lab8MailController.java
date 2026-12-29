package com.edu.lab.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.edu.lab.dto.MailInfo;
import com.edu.lab.service.mail.MailService;
@Controller
@RequestMapping("/lab8/mail")
public class Lab8MailController {
  @Autowired
  private MailService mailService;
  
  @GetMapping({"","/index"})
  public String index(Model model){
    model.addAttribute("queueSize", mailService.getQueueSize());
    return "lab8/mail";
  }

  @PostMapping("/send")
  public String handleSend(
    @RequestParam String to,
    @RequestParam String subject,
    @RequestParam String body,
    @RequestParam(defaultValue = "queue") String mode,
    RedirectAttributes ra
  ){
    MailInfo mail = new MailInfo(to,subject,body);
    long start=System.currentTimeMillis();
    if("direct".equals(mode)){
      mailService.send(mail);
      long elapsed = System.currentTimeMillis() - start;
      ra.addFlashAttribute("msg", "đẵ gọi gữi trực tiếp tới" + to + " (Request mất" + elapsed + " ms).");
    }else{
      mailService.push(mail);
      long elapsed = System.currentTimeMillis() - start;
      ra.addFlashAttribute("msg", "Đã đẩy vào HÀNG ĐỢI gửi nền tới " + to
                    + " (Request chỉ mất " + elapsed + " ms — xem Console sau tối đa 5 giây!).");
    }
    return "redirect:/lab8/mail";
  }
}
