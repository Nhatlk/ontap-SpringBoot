package com.edu.lab.dto;

import java.math.BigDecimal;

public interface PriceSegmentReport {
    String getSegment();        // Giá rẻ / Trung bình / Cao cấp
    Long getPackageCount();
    BigDecimal getAvgPrice();
}
/*
NOTE-NativeSQL
NOTE-INTERFACE PROJECTION: Kỹ thuật dùng JDK Dynamic Proxy biến dữ liệu thô thành Object
- là kỹ thuật dùng JDK Dynamic Proxy của Java để tự động tạo ra một class ẩn danh thực thi interface của bạn ngay lúc chương trình đang chạy (Runtime), giúp ánh xạ từng cột dữ liệu thô (Object[] / Tuple) từ database thành các hàm get...() sạch sẽ.

NOTE-INTERFACE PROJECTION:Runtime Proxy
Cơ chế "Ảo thuật" của Interface Projection (Runtime Proxy)

Để giải cứu bạn khỏi việc ép kiểu Object[] thủ công khi dùng Native SQL, Spring Data JPA đưa ra cơ chế Interface Projection:
1. Việc của bạn (Viết cái vỏ): Bạn chỉ cần khai báo một interface rỗng ruột, chỉ liệt kê tên các cột muốn lấy dưới dạng hàm get...():java
public interface PriceSegmentReport {
    String getSegment();       // Khớp với cột: AS segment
    Long getPackageCount();    // Khớp với cột: AS packageCount
    BigDecimal getAvgPrice();  // Khớp với cột: AS avgPrice
}
2. Việc của Spring (Đúc cái ruột lúc chạy): Khi câu Native SQL chạy xong và trả về List<Object[]> kèm tên các cột (segment, packageCount, avgPrice), Spring sẽ dùng kỹ thuật Dynamic Proxy để tự động tạo ra một object ngầm trong bộ nhớ (tạm gọi là Proxy$PriceSegmentReport), lưu sẵn dữ liệu thô bên trong.
3. Khi bạn gọi item.getSegment() ở Thymeleaf hay Java: Object ngầm của Spring sẽ tự động tìm đúng cột có alias segment, ép kiểu sang String và trả về cho bạn.


Phân loại dữ liệu gốc trả về từ tầng dưới của JpaRepository

1. Khi truy vấn cả Entity (ví dụ findAll(), SELECT p FROM ConsultationPackage p):
	• Tầng Hibernate bên dưới tự động ánh xạ các cột trong bảng vào từng thuộc tính đã gắn @Column, nên kết quả trả về thẳng là List<ConsultationPackage> (không cần dùng Projection).
2. Khi truy vấn các cột rời rạc hoặc cột tính toán (SELECT p.category.name, COUNT(p.id), SUM(p.price) ...):
	• Vì kết quả không khớp với bất kỳ bảng/Entity nào trong database cả, nên trình điều khiển database (JDBC) chỉ biết trả về một danh sách các mảng thô List<Object[]> (mỗi phần tử Object đại diện cho một dòng, chứa các ô dữ liệu chưa định kiểu).
	• Chính vì làm việc trực tiếp với List<Object[]> rất cực (phải ép kiểu thủ công (String) row, (Long) row dễ văng lỗi ClassCastException), nên Spring Data JPA mới sinh ra Interface Projection (và hỗ trợ SELECT new ... của JPQL) để tự động bọc cái Object[] thô đó thành một object có hàm get...() sạch sẽ cho bạn dùng.


3 lý do kỹ thuật cốt lõi khiến Spring bắt buộc dùng interface:

1. Giới hạn của JDK Dynamic Proxy trong Java chuẩn:
	• Lớp java.lang.reflect.Proxy của Java sinh ra một class ngầm dạng: class $Proxy123 extends Proxy implements PriceSegmentReport.
	• Vì Java không hỗ trợ đa kế thừa class (mà class ảo đã phải extends Proxy của Java rồi), nên kiểu của bạn bắt buộc phải là interface thì class ảo mới implements được.
	• Nếu bạn đưa vào một class thường (hoặc record vốn mặc định là final), JDK Dynamic Proxy sẽ bó tay.
2. Tách biệt hoàn toàn "Tên cột cần lấy" khỏi "Cách lưu trữ":
	• interface không có biến thành viên (field) hay bộ nhớ riêng, nó chỉ định nghĩa hành vi (các hàm get...()).
	• Nhờ đó, Spring không cần phải nhồi dữ liệu vào từng field như class, mà giữ nguyên dữ liệu thô (Tuple / Map) từ database ở bên dưới; chỉ khi nào bạn gọi hàm get...() thì Proxy mới móc dữ liệu ra.
3. Tránh rủi ro sai constructor hoặc thiếu setter:
	• Nếu dùng class hoặc record, Spring phải dò tìm constructor khớp đúng thứ tự tham số hoặc tìm hàm set...() để gán dữ liệu — rất dễ lỗi khi câu Native SQL đổi thứ tự cột.
	• Với interface, bạn chỉ cần khai báo đúng tên hàm getXxx(), thứ tự viết trên dưới trong interface không quan trọng, miễn khớp bí danh AS xxx là chạy.
*/