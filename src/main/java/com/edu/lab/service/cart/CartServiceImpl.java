package com.edu.lab.service.cart;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.edu.lab.dto.CartItemDto;
import com.edu.lab.repo.WorkshopRepo;

@Service
@SessionScope
public class CartServiceImpl implements CartService {
  @Autowired
  private WorkshopRepo wsrp;
  private final Map<Integer, CartItemDto> items = new LinkedHashMap<>();

  @Override
  public void add(Integer packageId) {
        if (items.containsKey(packageId)) {
            return;
        }
        wsrp.findById(packageId).ifPresent(ws -> {
            if (ws.remainingSlots() > 0) {
                wsrp.save(ws.decrementSlot()); // Giữ 1 chỗ khi cho vào giỏ
                items.put(packageId, new CartItemDto(ws.id(), ws.name(), ws.price(), null, null));
            }
        });
    }
  @Override
    public void remove(Integer packageId) {
      CartItemDto removed = items.remove(packageId);
      if(removed !=null){
        wsrp.findById(packageId).ifPresent(ws -> wsrp.save(ws.incrementSlot()));
      }
    }

    @Override
    public void clear() {
      for (Integer packageId : items.keySet()) {
            wsrp.findById(packageId).ifPresent(ws ->
                wsrp.save(ws.incrementSlot())
            );
        }
        items.clear();
    }

    @Override
    public Collection<CartItemDto> getItems() {
        return items.values();
    }

    @Override
    public int getTotalCount() {
        return items.size();
    }
    
    @Override
    public BigDecimal getTotalAmount(){
      return items.values().stream() // NOTE items.values(), hàm này trả về một Collection<CartItemDto>
            .map(CartItemDto::price) // NOTE-LAMBADA  Method Reference (Tham chiếu phương thức). Nó là cách viết rút gọn của Lambda Expression khi biểu thức Lambda đó chỉ làm đúng một việc duy nhất là gọi lại một hàm có sẵn.
            // NOTE => lấy hết price trong cái list này ra 
            .reduce(BigDecimal.ZERO,BigDecimal::add); 
            // NOTE-BIGDECEMAL để cộng các price lại thì không dùng toán tử + dược vì BigDecimal là Object => use add() 
            // NOTE-REDUCE reduce này giống JS chỉ khác ở thứ tự truyền tham số 
            // NOTE Trong JavaScript: Truyền hàm xử lý trước, giá trị khởi tạo (0) đặt ở cuối
            // NOTE-BIGDECEMAL Trong Java: Truyền giá trị khởi tạo (BigDecimal.ZERO) ở đầu, hàm xử lý đặt ở sau:
    }
}
