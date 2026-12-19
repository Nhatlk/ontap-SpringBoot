package com.edu.lab.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.edu.lab.entity.Product;
import com.edu.lab.repo.ProductRepo;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepo productRepository;

    @Override
    public Page<Product> findByPriceRange(Double min, Double max, Pageable pageable) {
        return productRepository.findByPriceRange(min, max, pageable);
    }
    

    @Override
    public Product findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return productRepository.findById(id.trim()).orElse(null);
    }

    @Override
    public String create(Product product) {
        String id = product.getId().trim();
        product.setId(id);
        product.setName(product.getName().trim());

        if (productRepository.existsById(id)) {
            return "Mã sản phẩm '" + id + "' đã tồn tại, không thể thêm mới!";
        }
        productRepository.save(product);
        return null;
    }

    @Override
    public String update(Product product) {
        String id = product.getId().trim();
        product.setId(id);
        product.setName(product.getName().trim());

        if (!productRepository.existsById(id)) {
            return "Không tìm thấy mã sản phẩm '" + id + "' để cập nhật!";
        }
        productRepository.save(product);
        return null;
    }
}