package com.edu.lab.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.edu.lab.entity.ConsultationCategory;
import com.edu.lab.entity.ConsultationPackage;
import com.edu.lab.repo.CategoryRepo;
import com.edu.lab.repo.PackageRepo;

import jakarta.validation.Valid;

/**
 * Lab6PackageController
 */
@Controller
@RequestMapping("/lab6/package")
public class Lab6PackageController {
  @Autowired
  private PackageRepo packageRepo;
  @Autowired
  private CategoryRepo categoryRepo;

  private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "price", "duration");

  /*
    NOTE-ModelAttribute 
    Khác với `@ModelAttribute` đặt ở tham số hàm (dùng để hứng dữ liệu form gửi lên), khi bạn đặt **@ModelAttribute** **lên trên một phương thức**, nó mang ý nghĩa khác:
    Phương thức đó sẽ tự động được Spring gọi chạy **trước** mọi phương thức xử lý request (`@GetMapping`, `@PostMapping`...)

    Kết quả trả về của hàm sẽ được Spring tự động đưa vào `Model` dưới tên biến là `"categories"` (tương đương `model.addAttribute("categories", ...)`), giúp mọi View của Controller này dùng chung được mà không cần viết lặp lại trong từng hàm
  */
  @ModelAttribute("categories")
  public List<ConsultationCategory> populateCategories(){
    return categoryRepo.findAll(Sort.by("name").ascending());
  }
  /*NOTE-SORT: Spring Data JPA cung cấp sẵn hàm nạp chồng **findAll(Sort)** trả về `List
    Vì `CategoryRepo` kế thừa `JpaRepository` (mà `JpaRepository` lại kế thừa từ `PagingAndSortingRepository`), nên ngoài `findAll()` không tham số, Spring Data JPA cung cấp sẵn hàm nạp chồng **findAll(Sort)** trả về `List
    - Sort.by("name") -> name là thuộc tính bên trong Entity `ConsultationCategory`
  */

  @GetMapping({"","/index"})
  public String index(
    @RequestParam(defaultValue = "0" ) int page,
    @RequestParam(defaultValue = "3") int size,
    @RequestParam(defaultValue = "id") String sortBy,
    @RequestParam(defaultValue = "desc") String dir,
    Model model 
    ){
    loadPageData(model, page, size, sortBy, dir);
    model.addAttribute("item", new ConsultationPackage());
    return "lab6/package/index";
  }

  @GetMapping("/edit/{id}")
  public String edit(
    @PathVariable("id") Integer id,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "3" ) int size,
    @RequestParam(defaultValue = "id" ) String sortBy,
    @RequestParam(defaultValue = "desc" ) String dir,
    Model model,
    RedirectAttributes ra
  ) {
      return packageRepo.findById(id)
              .map(pkg -> {
                loadPageData(model, page, size, sortBy, dir);
                model.addAttribute("item", pkg);
                return "lab6/package/index";
              })
              .orElseGet(() -> {
                ra.addFlashAttribute("error", "Không tìm thấy gói tư vấn ID = " +id );
                return "redirect:/lab6/package";
              });
  }
  
    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("item") ConsultationPackage item,
            BindingResult result,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String dir,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            loadPageData(model, page, size, sortBy, dir);
            return "lab6/package/index";
        }
        boolean isNew = (item.getId() == null);
        packageRepo.save(item);
        ra.addFlashAttribute("msg", isNew
                ? "Thêm mới gói tư vấn thành công!"
                : "Cập nhật gói tư vấn #" + item.getId() + " thành công!");
        return "redirect:/lab6/package?page=" + page + "&sortBy=" + sortBy + "&dir=" + dir;
    }
    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable("id") Integer id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String dir,
            RedirectAttributes ra) {

        try {
            if (packageRepo.existsById(id)) {
                packageRepo.deleteById(id);
                ra.addFlashAttribute("msg", "Đã xóa gói tư vấn #" + id);
            }
        } catch (DataIntegrityViolationException ex) {
            // Bắt lỗi FK khi gói tư vấn (VD: gói #1) đã có trong BookingDetails
            ra.addFlashAttribute("error", "Không thể xóa gói #" + id + " vì đã có lịch đặt (BookingDetails) tham chiếu!");
        }
        return "redirect:/lab6/package?page=" + page + "&sortBy=" + sortBy + "&dir=" + dir;
    }
  


  private void loadPageData(Model model, int page, int size, String sortBy, String dir) {
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Direction direction = "asc".equalsIgnoreCase(dir) ? Direction.ASC : Direction.DESC;
        //Direction chỉ có 2 giá trị mặt định desc & asc
        int safePage = Math.max(0, page);

        Pageable pageable = PageRequest.of(safePage, size, Sort.by(direction, safeSort));
        Page<ConsultationPackage> packagePage = packageRepo.findAll(pageable);

        model.addAttribute("pageData", packagePage);
        model.addAttribute("sortBy", safeSort);
        model.addAttribute("dir", direction.name().toLowerCase());
        model.addAttribute("reverseDir", direction == Direction.ASC ? "desc" : "asc");
    }
    /*NOTE-SORT: Sort.by(): bắt buộc phải khớp với tên thuộc tính trong entity

    NOTE-PAGEABLE
    PageRequest: có 3 tham số
    - pageNumber: số thứ tự của trang muốn lấy, Trang 1 ngoài giao diện tương ứng với chỉ mục `0` ở backend
      + Hàm `Math.max(0, page)` giúp chặn trường hợp URL truyền số trang âm.
    - pageSize: số lượng bản ghi tối đa trên 1 trang
    - Sort.by(direction, safeSort):Tiêu chí sắp xếp đi kèm (tùy chọn) — Spring Data JPA sẽ tự nối `ORDER BY` tương ứng vào câu truy vấn

    NOTE-Page (Kết quả trả về)
    - Khi truyền `pageable` vào `packageRepo.findAll(pageable)`, thay vì trả về `List<ConsultationPackage> Spring trả về một đối tượng Page<ConsultationPackage>
    - Đối tượng `Page` hoạt động như một "thùng chứa thông minh" gồm **dữ liệu của trang hiện tại** và **siêu dữ liệu (Metadata)** để Thymeleaf vẽ thanh phân trang

    NOTE-Lưu ý
    - **Lưu ý về cơ chế chạy ngầm:** Khi phương thức Repository trả về `Page<T>
    Spring Data JPA sẽ tự động chạy **2 câu SQL** xuống database: 1 câu lấy dữ liệu của trang hiện tại và 
    1 câu `COUNT` để tính tổng số bản ghi (`totalElements`) và tổng số trang (`totalPages`)
    */
}
