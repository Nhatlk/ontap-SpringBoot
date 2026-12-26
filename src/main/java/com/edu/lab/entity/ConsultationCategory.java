package com.edu.lab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ConsultationCategories")
public class ConsultationCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotBlank(message = "Tên loại tư vấn không được để trống")
    @Column(name = "name", columnDefinition = "NVARCHAR(150)", nullable = false)
    private String name;

    // BẮT BUỘC loại trừ khỏi toString/equals để tránh StackOverflowError (vòng lặp vô hạn 1-N)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "category")
    private List<ConsultationPackage> packages;
}