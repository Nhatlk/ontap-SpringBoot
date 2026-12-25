package com.edu.lab.dto;

import java.math.BigDecimal;

public record WorkshopDto(
    Integer id,
    String name,
    BigDecimal price,
    int remainingSlots
) {
    // Method tiện ích trả về một bản sao mới đã giảm 1 chỗ (vì record là immutable)
    public WorkshopDto decrementSlot() {
        return new WorkshopDto(id, name, price, Math.max(0, remainingSlots - 1));
    }
    public WorkshopDto incrementSlot() {
    return new WorkshopDto(id, name, price, remainingSlots + 1);
}
}