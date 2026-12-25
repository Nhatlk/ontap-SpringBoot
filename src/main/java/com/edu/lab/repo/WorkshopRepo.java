package com.edu.lab.repo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.edu.lab.dto.WorkshopDto;

@Repository
public class WorkshopRepo {
  // Lưu tạm trên RAM bằng Map để tìm theo ID O(1)
  private final Map<Integer,WorkshopDto> workshops = new LinkedHashMap<>();

  public WorkshopRepo(){
    workshops.put(1, new WorkshopDto(1, "Tư vấn lộ trình Java Spring Boot 1-1", new BigDecimal("350000"), 5));
        workshops.put(2, new WorkshopDto(2, "Sửa CV & Phỏng vấn thử Intern/Fresher", new BigDecimal("250000"), 2));
        workshops.put(3, new WorkshopDto(3, "Định hướng chuyên ngành AI & Dữ liệu", new BigDecimal("500000"), 0)); // Hết chỗ để test
        workshops.put(4, new WorkshopDto(4, "Luyện phỏng vấn Tiếng Anh IT", new BigDecimal("400000"), 3));
  }
  public List<WorkshopDto> findAll(){
    return new ArrayList<>(workshops.values());
  }

  public Optional<WorkshopDto> findById(Integer id){
    return Optional.ofNullable(workshops.get(id));
  }
  public void save(WorkshopDto updated){
    workshops.put(updated.id(), updated);
  }

}
