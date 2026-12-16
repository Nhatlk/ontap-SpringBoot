package com.edu.lab.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.edu.lab.dto.SystemOverview;


@Controller
public class HomeController {
  @GetMapping({"/", "/home/index"})
  public String home(Model model) {
      SystemOverview systemOverview = new SystemOverview();
      model.addAttribute("system", systemOverview);
      return "home/index";
  }
  @GetMapping("/api/status")
  @ResponseBody
  public SystemOverview getSystemStatus() {
      return new SystemOverview();
  }
}

