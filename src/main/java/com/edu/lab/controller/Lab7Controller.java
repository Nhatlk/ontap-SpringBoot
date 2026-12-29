package com.edu.lab.controller;


import com.edu.lab.entity.ConsultationCategory;
import com.edu.lab.entity.ConsultationPackage;
import com.edu.lab.repo.CategoryRepo;
import com.edu.lab.repo.PackageRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/lab7")
public class Lab7Controller {

    private static final Set<String> ALLOWED_SORTS = Set.of("id", "name", "price", "duration");
    @Autowired
    private  PackageRepo packageRepo;
    @Autowired
    private  CategoryRepo categoryRepo;


    @ModelAttribute("categories")
    public List<ConsultationCategory> populateCategories() {
        return categoryRepo.findAll(Sort.by("name").ascending());
    }

    @GetMapping({"", "/index"})
    public String index(
            @RequestParam(defaultValue = "search") String tab,
            // Tham số cho Tab 1: JPQL Lọc động + Phân trang
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            // Tham số cho Tab 2: DSL
            @RequestParam(defaultValue = "200000") BigDecimal dslMin,
            @RequestParam(defaultValue = "500000") BigDecimal dslMax,
            // Tham số cho Tab 3: @NamedQuery
            @RequestParam(defaultValue = "90") Integer minDuration,
            Model model) {

        model.addAttribute("tab", tab);

        switch (tab) {
            case "dsl" -> {
                model.addAttribute("dslMin", dslMin);
                model.addAttribute("dslMax", dslMax);
                model.addAttribute("dslPriceList", packageRepo.findByPriceBetweenOrderByPriceAsc(dslMin, dslMax));
                model.addAttribute("inactiveList", packageRepo.findByActive(false));
                model.addAttribute("activeCount", packageRepo.countByActiveTrue());
            }
            case "named-native" -> {
                model.addAttribute("minDuration", minDuration);
                model.addAttribute("namedList", packageRepo.findLongActivePackages(minDuration));
                model.addAttribute("top5NativeList", packageRepo.findTop5MostExpensiveActive());
            }
            case "report" -> {
                model.addAttribute("categoryReports", packageRepo.getReportByCategory());
                model.addAttribute("segmentReports", packageRepo.getPriceSegmentReport());
            }
            default -> { // tab = "search" (JPQL lọc động + Phân trang)
                String safeSort = ALLOWED_SORTS.contains(sortBy) ? sortBy : "price";
                Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
                Pageable pageable = PageRequest.of(Math.max(0, page), size, Sort.by(direction, safeSort));

                String cleanKeyword = (keyword != null) ? keyword.trim() : "";
                Page<ConsultationPackage> pageData = packageRepo.searchAdvanced(
                        cleanKeyword, categoryId, minPrice, maxPrice, active, pageable);

                model.addAttribute("pageData", pageData);
                model.addAttribute("keyword", cleanKeyword);
                model.addAttribute("categoryId", categoryId);
                model.addAttribute("minPrice", minPrice);
                model.addAttribute("maxPrice", maxPrice);
                model.addAttribute("active", active);
                model.addAttribute("sortBy", safeSort);
                model.addAttribute("dir", direction.name().toLowerCase());
            }
        }

        return "lab7/index";
    }
}