package com.edu.lab.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ConsultationPackages")
@NamedQuery(
    name = "ConsultationPackage.findActiveByDuration",
    query="SELECT p FROM ConsultationPackage p WHERE p.active = true AND p.duration >= :minDuration ORDER BY p.duration DESC, p.price ASC"
)
public class ConsultationPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotNull(message = "Vui lòng chọn loại tư vấn")
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private ConsultationCategory category;

    @NotBlank(message = "Tên gói tư vấn không được để trống")
    @Column(name = "name", columnDefinition = "NVARCHAR(150)", nullable = false)
    private String name;

    @Column(name = "image", columnDefinition = "NVARCHAR(255)")
    private String image;

    @NotNull(message = "Học phí không được để trống")
    @Min(value = 0, message = "Học phí không được âm")
    @Column(name = "price", precision = 18, scale = 2, nullable = false)
    private BigDecimal price;

    @NotNull(message = "Thời lượng không được để trống")
    @Min(value = 15, message = "Thời lượng tối thiểu 15 phút")
    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "description", columnDefinition = "NVARCHAR(500)")
    private String description;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}

    // NOTE-NAMEQUERY: anno của JPA
    // @NamedQuery là một annotation của JPA dùng để định nghĩa sẵn các câu truy vấn JPQL cố định, có đặt tên ngay trên class Entity, giúp biên dịch trước câu lệnh lúc khởi động ứng dụng và tái sử dụng ở nhiều nơi.

    // NOTE-NAMEQUERY: Tại sao lại dùng @NamedQuery? (Lợi ích chính)

    // • Bắt lỗi cú pháp ngay lúc khởi động (Fail-fast): Khi chạy ứng dụng Spring Boot, Hibernate sẽ quét và biên dịch toàn bộ các @NamedQuery ngay lập tức. Nếu bạn gõ sai tên field (ví dụ p.duraton) hay sai cú pháp JPQL, app sẽ báo lỗi ngay lúc start chứ không đợi đến lúc người dùng bấm gọi API mới sập.
    // • Tối ưu hiệu năng nhẹ: Vì câu JPQL đã được dịch sẵn sang cây cú pháp SQL ngay từ đầu nên khi gọi tới, hệ thống không tốn thời gian phân tích lại chuỗi query.
    // • Tái sử dụng gọn gàng: Đặt tên một lần ở Entity (theo chuẩn TênEntity.tênHàm), bên Repository chỉ cần khai báo đúng tên hàm đó là Spring Data JPA tự động hiểu và khớp vào câu query.

