package com.edu.lab.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PackageSummary (
  Integer id,
  String name,
  String categoryName,
  BigDecimal price,
  int durationMinutes,
  String status,
  LocalDate openDate
){
  public boolean isVip(){
    return price.compareTo(BigDecimal.valueOf(350_000)) >= 0;
  }
}
