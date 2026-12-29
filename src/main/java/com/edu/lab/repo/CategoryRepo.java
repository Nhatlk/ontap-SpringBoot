package com.edu.lab.repo;


import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.lab.entity.ConsultationCategory;


public interface CategoryRepo extends JpaRepository<ConsultationCategory, Integer> {
  String getcategoryName();
  Long getPackageCount();
  BigDecimal getTotalPrice(); 
  BigDecimal getMaxPrice();
  Double getAvgPrice();
}