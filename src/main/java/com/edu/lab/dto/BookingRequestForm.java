package com.edu.lab.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public record BookingRequestForm(
    @NotBlank(message = "Họ và tên không được để trống")
    @Size(min = 3, max = 100, message = "Họ và tên từ 3 đến 100 ký tự")
    String fullName,

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    String email,

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    String phone,

    @NotNull(message = "Vui lòng chọn ngày hẹn")
    @FutureOrPresent(message = "Ngày hẹn phải từ hôm nay trở đi")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    LocalDate preferredDate,

    @Size(max = 300, message = "Ghi chú tối đa 300 ký tự")
    String note
) {}