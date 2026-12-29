package com.edu.lab.controller;

import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;

import com.edu.lab.entity.ConsultationCategory;
import com.edu.lab.repo.CategoryRepo;
import com.edu.lab.repo.PackageRepo;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/lab6/category")
public class Lab6CategoryController {
  @Autowired
  private CategoryRepo categoryRepo;
  @Autowired
  private PackageRepo packageRepo;

  @GetMapping
    public String index(Model model) {
        model.addAttribute("item", new ConsultationCategory());
        model.addAttribute("items", categoryRepo.findAll());
        return "lab6/category/index";
    }
  @GetMapping("/edit/{id}")
  public String edit(@PathVariable("id") Integer id, Model model, RedirectAttributes ra) {
      return categoryRepo.findById(id)
            .map(category -> {
              model.addAttribute("item", category);
              model.addAttribute("items", categoryRepo.findAll());
              return "lab6/category/index";
            })
            .orElseGet(() -> { // NOTE-LAMBADA : Supplier
              ra.addFlashAttribute("error", "Không tìm thấy loại tư vấn ID = " + id);
              return "redirect:/lab6/category";
            });
            /* 
              NOTE-LAMBADA :Supplier
              
                              Supplier<String> randomCodeSuplier = () -> "code_" + Math.random();
                              String code = randomCodeSuplier.get()
              - ko nhận gì cả 
              - lúc khai báo chưa hề chạy khi gọi get() nó mới tính toán và return result
            */
  }

  @GetMapping("/save")
  public String save(
    @Valid @ModelAttribute("item") ConsultationCategory item,
    BindingResult result,
    Model model,
    RedirectAttributes ra
  ) {

    if(result.hasErrors()){
      model.addAttribute("items", categoryRepo.findAll());
      return "lab6/category/index";
    }
    
    boolean isNew = (item.getId() == null);
    categoryRepo.save(item);
    ra.addFlashAttribute("msg", isNew ? "Thêm gói mới loại tư vấn thành công !" : "Cập nhật loại tư vấn #" + item.getId() + "thành công");
      return "redirect:/lab6/category";
  }

  @GetMapping("/delete/{id}")
  public String delete (@PathVariable("id") Integer id , RedirectAttributes ra){
    if(packageRepo.existsByCategory_Id(id)){
      ra.addFlashAttribute("error", "Không thể xóa ! loại tư vấn #" +id + "đang có gói tư vấn tham chiếu");
      return "redirect:/lab6/category";
    }
    if (categoryRepo.existsById(id)) {
            categoryRepo.deleteById(id);
            ra.addFlashAttribute("msg", "Đã xóa loại tư vấn #" + id);
        }
    return "redirect:/lab6/category";
  }
  
}
