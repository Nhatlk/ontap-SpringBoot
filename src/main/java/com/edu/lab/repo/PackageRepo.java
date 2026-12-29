package com.edu.lab.repo;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.edu.lab.dto.CategoryReport;
import com.edu.lab.dto.PriceSegmentReport;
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


  //NOTE-DSL ================= 1. QUERY DSL (DERIVED QUERY METHODS) =================
    List<ConsultationPackage> findByActive(Boolean active);

    List<ConsultationPackage> findByPriceBetweenOrderByPriceAsc(BigDecimal min, BigDecimal max);

    Page<ConsultationPackage> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    long countByActiveTrue();
  ;

  //NOTE-JPQL
  // ================= 2. JPQL (@Query) =================
    // Lọc động nhiều điều kiện + Phân trang (bỏ qua tham số nếu null/rỗng)
  // Page<ConsultationPackage> findByNameContainingIginoreCase(String keywork, Pageable page);

    @Query("""
           SELECT p FROM ConsultationPackage p
           WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
             AND (:categoryId IS NULL OR p.category.id = :categoryId)
             AND (:minPrice IS NULL OR p.price >= :minPrice)
             AND (:maxPrice IS NULL OR p.price <= :maxPrice)
             AND (:active IS NULL OR p.active = :active)
           """)
    Page<ConsultationPackage> searchAdvanced(
            @Param("keyword") String keyword,
            @Param("categoryId") Integer categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("active") Boolean active,
            Pageable pageable);


    // Thống kê tổng hợp theo từng loại tư vấn 
    @Query("""
        SELECT p.category.name AS categoryName,
              Count(p.id) AS packageCount,
              SUM(p.price)     AS totalPrice,
              MIN(p.price)     AS minPrice,
              MAX(p.price)     AS maxPrice
        FROM ConsultationPackage p
        GROUP BY p.category.name
        ORDER BY SUM(p.price) DESC
      """)
      List<CategoryReport> getReportByCategory();

      //NOTE-NamedQuery 3. @NamedQuery (Khai báo trên Entity) =================
    @Query(name = "ConsultationPackage.findActiveByDuration")
    List<ConsultationPackage> findLongActivePackages(@Param("minDuration") Integer minDuration);

    // NOTE-SQL================= 4. NATIVE SQL (SQL Server thuần) =================
    // Lấy Top 5 gói đắt nhất đang mở bằng từ khóa TOP đặc thù của SQL Server
    @Query( value = "SELECT TOP 5 * FROM ConsultationPackages WHERE active = 1 ORDER BY price DESC",
            nativeQuery = true)
    List<ConsultationPackage> findTop5MostExpensiveActive();
    // Thống kê theo phân khúc giá bằng CASE WHEN của SQL Server
    @Query(value = """
           SELECT
               CASE
                   WHEN price < 300000 THEN N'Phổ thông (< 300k)'
                   WHEN price <= 600000 THEN N'Trung cấp (300k - 600k)'
                   ELSE N'Chuyên sâu (> 600k)'
               END AS segment,
               COUNT(id) AS packageCount,
               AVG(price) AS avgPrice
           FROM ConsultationPackages
           GROUP BY
               CASE
                   WHEN price < 300000 THEN N'Phổ thông (< 300k)'
                   WHEN price <= 600000 THEN N'Trung cấp (300k - 600k)'
                   ELSE N'Chuyên sâu (> 600k)'
               END
           ORDER BY avgPrice ASC
           """, nativeQuery = true)
    List<PriceSegmentReport> getPriceSegmentReport();
}