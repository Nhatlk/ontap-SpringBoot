package com.edu.lab.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Products")
public class Product {

    @Id
    @Column(name = "Id", length = 20, nullable = false)
    @NotBlank(message = "Mã sản phẩm không được để trống!")
    @Size(max = 20, message = "Mã sản phẩm tối đa 20 ký tự!")
    private String id;

    @Column(name = "Name", columnDefinition = "NVARCHAR(50)", nullable = false)
    @NotBlank(message = "Tên sản phẩm không được để trống!")
    @Size(max = 50, message = "Tên sản phẩm tối đa 50 ký tự!")
    private String name;

    @Column(name = "Price", nullable = false)
    @NotNull(message = "Đơn giá không được để trống!")
    @PositiveOrZero(message = "Đơn giá phải lớn hơn hoặc bằng 0!")
    private Double price;

    @Column(name = "CreateDate", nullable = false)
    @NotNull(message = "Ngày nhập không được để trống!")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createDate;
}