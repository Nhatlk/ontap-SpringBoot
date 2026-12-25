package com.edu.lab.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CartItemDto (
    Integer packageId,
    String name,
    BigDecimal price,
    LocalDate preferredDate,
    String preferredTime
){ 
  public CartItemDto withSchedule(LocalDate date , String time){
    return new CartItemDto(packageId, name, price, date, time);
  }
}
