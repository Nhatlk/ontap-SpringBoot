package com.edu.lab.controller;

import com.edu.lab.dto.BookingRequestForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/lab4")
public class Lab4Controller {

    private static final Path UPLOAD_DIR = Paths.get("uploads");

    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("bookingForm",
                new BookingRequestForm("", "", "", LocalDate.now(), ""));
        return "lab4/index";
    }

    @PostMapping("/submit")
    public String submit(
            @Valid @ModelAttribute("bookingForm") BookingRequestForm form,
            BindingResult result,
            @RequestParam(value = "cvFile", required = false) MultipartFile cvFile,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("errorMessage", "Vui lòng kiểm tra lại các trường báo đỏ!");
            return "lab4/index";
        }

        // Xử lý Upload file dùng Optional thay cho if (cvFile != null && !cvFile.isEmpty())
        String savedFileName = Optional.ofNullable(cvFile)
                .filter(f -> !f.isEmpty())
                .map(this::saveFile)
                .orElse("Không đính kèm CV");

        redirectAttributes.addFlashAttribute("successMessage",
                "Đăng ký thành công cho " + form.fullName() + " | File CV: " + savedFileName);
        return "redirect:/lab4/index";
    }

    private String saveFile(MultipartFile file) {
        try {
            if (!Files.exists(UPLOAD_DIR)) {
                Files.createDirectories(UPLOAD_DIR);
            }
            String original = Optional.ofNullable(file.getOriginalFilename()).orElse("cv.pdf");
            String uniqueName = UUID.randomUUID() + "_" + original.replaceAll("\\s+", "_");
            Files.copy(file.getInputStream(), UPLOAD_DIR.resolve(uniqueName));
            return uniqueName;
        } catch (IOException e) {
            throw new RuntimeException("Lỗi lưu file: " + e.getMessage(), e);
        }
    }
}