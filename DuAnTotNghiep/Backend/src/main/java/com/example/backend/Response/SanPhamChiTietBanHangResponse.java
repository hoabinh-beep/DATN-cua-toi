package com.example.backend.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SanPhamChiTietBanHangResponse {
    private Integer id;
    private Integer idSanPham;
    private String maSanPhamChiTiet;
    private String tenSanPhamChiTiet;
    private String tenSanPham;
    private Integer idDanhMuc;
    private String tenDanhMuc;
    private String tenMauSac;
    private String tenKichThuoc;
    private String tenChatLieu;
    private String tenThuongHieu;
    private BigDecimal giaBan;
    private Integer soLuongTon;
    private Boolean trangThai;
}
