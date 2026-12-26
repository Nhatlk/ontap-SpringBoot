package com.edu.lab.repo;


import com.edu.lab.entity.ConsultationCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<ConsultationCategory, Integer> {
}