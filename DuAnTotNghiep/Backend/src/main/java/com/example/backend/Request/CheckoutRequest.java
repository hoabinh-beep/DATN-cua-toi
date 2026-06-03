package com.example.backend.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CheckoutRequest {
    private Integer idKhachHang;
    private String maVoucher;
    private BigDecimal phiVanChuyen;
    private String tenNguoiNhan;
    private String soDienThoaiNguoiNhan;
    private String diaChiGiaoHang;
    private String loaiHoaDon;
    private String ghiChu;
}
