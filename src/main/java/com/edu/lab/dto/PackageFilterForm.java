package com.edu.lab.dto;

public record PackageFilterForm(String keyword , Integer categoryId,Double maxPrice) {
    //compact constructor
    // => không có dấu ngoặc tròn () chính là thân của Constructor chính (Canonical Constructor) chứ không phải Constructor phụ. vì nó là constructor chính rồi nên ko cần gán lại this 
    // constructor phụ là constructor có tham số khác với constructor chính phải dùng this, còn constructor chính là constructor có tất cả các tham số của record.
    public  PackageFilterForm{
        keyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
    }
    //method
    // chỉ được đọc chứ cx ko thể thay thế biến final của record
    public boolean hasAnyFilter(){
        return keyword != null || categoryId != null || maxPrice != null;
    }
}
