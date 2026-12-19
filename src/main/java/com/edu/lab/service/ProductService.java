package com.edu.lab.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.edu.lab.entity.Product;

public interface ProductService {

    Page<Product> findByPriceRange(Double min, Double max, Pageable pageable);

    Product findById(String id);

    // Trả về null nếu thành công, trả về chuỗi thông báo lỗi nếu vi phạm nghiệp vụ
    String create(Product product);

    String update(Product product);
}