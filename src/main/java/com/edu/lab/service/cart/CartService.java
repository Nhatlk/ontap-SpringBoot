package com.edu.lab.service.cart;

import java.math.BigDecimal;
import java.util.Collection;

import com.edu.lab.dto.CartItemDto;

public interface CartService {
  void add(Integer packageId);
    void remove(Integer packageId);
    void clear();
    Collection<CartItemDto> getItems();
    int getTotalCount();
    BigDecimal getTotalAmount();
}
