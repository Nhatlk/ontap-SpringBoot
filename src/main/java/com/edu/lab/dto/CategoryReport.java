package com.edu.lab.dto;


import java.math.BigDecimal;

public interface CategoryReport {
    String getCategoryName();   // Khớp alias AS categoryName
    Long getPackageCount();     // Khớp alias AS packageCount
    BigDecimal getTotalPrice(); // Khớp alias AS totalPrice
    BigDecimal getMinPrice();   // Khớp alias AS minPrice
    BigDecimal getMaxPrice();   // Khớp alias AS maxPrice
    Double getAvgPrice();       // Khớp alias AS avgPrice
}