package com.edu.lab.repo;




import org.springframework.data.jpa.repository.JpaRepository;

import com.edu.lab.entity.ConsultationCategory;


public interface CategoryRepo extends JpaRepository<ConsultationCategory, Integer> {

}