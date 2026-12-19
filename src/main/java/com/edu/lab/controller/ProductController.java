package com.edu.lab.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.edu.lab.entity.Product;
import com.edu.lab.service.ProductService;

import jakarta.validation.Valid;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String home() {
        return "redirect:/product/index";
    }

    // start
    @GetMapping("/product/index")
    public String index(
            @RequestParam(required = false) Double min,
            @RequestParam(required = false) Double max,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        model.addAttribute("product", new Product());
        loadTable(model, min, max, sort, dir, page);
        return "product/index";
    }

    // 2. Edit
    @GetMapping("/product/edit/{id}")
    public String edit(@PathVariable String id, Model model) {
        Product product = productService.findById(id);
        model.addAttribute("product", product != null ? product : new Product());
        loadDefaultTable(model);
        return "product/index";
    }

    // 3. Create
    @PostMapping("/product/create")
    public String create(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            loadDefaultTable(model);
            return "product/index";
        }

        String errorMsg = productService.create(product);
        if (errorMsg != null) {
            model.addAttribute("error", errorMsg);
            loadDefaultTable(model);
            return "product/index";
        }

        redirectAttributes.addFlashAttribute("success", "Thêm mới thành công!");
        return "redirect:/product/index";
    }

    // 4. Update
    @PostMapping("/product/update")
    public String update(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            loadDefaultTable(model);
            return "product/index";
        }

        String errorMsg = productService.update(product);
        if (errorMsg != null) {
            model.addAttribute("error", errorMsg);
            loadDefaultTable(model);
            return "product/index";
        }

        redirectAttributes.addFlashAttribute("success", "Cập nhật thành công!");
        return "redirect:/product/index";
    }

    // Utils
    private void loadTable(Model model, Double min, Double max, String sort, String dir, int page) {
        Sort sortObj = Sort.by(sort).ascending();
        if ("desc".equalsIgnoreCase(dir)) {
            sortObj = Sort.by(sort).descending();
        }

        Pageable pageable = PageRequest.of(page, 5, sortObj);
        Page<Product> pageData = productService.findByPriceRange(min, max, pageable);

        model.addAttribute("pageData", pageData);
        model.addAttribute("min", min);
        model.addAttribute("max", max);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("dir", dir);
        model.addAttribute("dir", dir);
        model.addAttribute("dir", dir);
    }

    private void loadDefaultTable(Model model) {
        loadTable(model, null, null, "id", "asc", 0);
    }
}