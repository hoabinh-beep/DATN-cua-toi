package com.example.backend.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GioHangChiTietResponse {
    private Integer id;
    private Integer idGioHang;
    private Integer idSanPhamChiTiet;
    private Integer idSanPham;
    private String maSanPhamChiTiet;
    private String tenSanPhamChiTiet;
    private String tenSanPham;
    private String mauSac;
    private String kichThuoc;
    private BigDecimal giaBan;
    private Integer soLuong;
    private BigDecimal thanhTien;
    private Integer soLuongTon;
    private Boolean trangThaiSanPhamChiTiet;
}
