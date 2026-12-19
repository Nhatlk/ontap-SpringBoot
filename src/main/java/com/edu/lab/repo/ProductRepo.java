package com.edu.lab.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.edu.lab.entity.Product;

@Repository
public interface ProductRepo extends JpaRepository<Product, String> {

        // Dùng chung cho cả: hiển thị mặc định, tìm theo khoảng giá (min, max), sắp xếp
        // và phân trang
        @Query("""
                        SELECT p FROM Product p
                        WHERE (:min IS NULL OR p.price >= :min)
                        AND (:max IS NULL OR p.price <= :max)
                        """)
        Page<Product> findByPriceRange(
                        @Param("min") Double min,
                        @Param("max") Double max,
                        Pageable pageable);
        
        
}