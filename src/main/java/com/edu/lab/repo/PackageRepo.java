package com.edu.lab.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.lab.entity.ConsultationPackage;

/**
 * CosultationPaackageRepo
 */
public interface PackageRepo extends JpaRepository<ConsultationPackage, Integer>{
  /*
    "SELECT cp.id FROM ConsultationPackage cp where cp.category.id = :id"
    -> return list id
    "FROM ConsultationPackage cp where cp.category.id = :id"
    -> return list cp
    NOTE-DSL: exitsBy -> SELECT TOP 1
  */
  boolean existsByCategory_Id(Integer Id);
  // NOTE-DSL: dấu gạch dưới _ báo Spring đi xuyên qua thuộc tính quan hệ @ManyToOne tên category, rồi lấy tiếp trường id của ConsultationCategory 
}