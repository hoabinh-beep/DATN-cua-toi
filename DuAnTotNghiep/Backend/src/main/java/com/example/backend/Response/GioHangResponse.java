package com.example.backend.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GioHangResponse {
    private Integer id;
    private Integer idKhachHang;
    private String maKhachHang;
    private String tenKhachHang;
    private Integer idTaiKhoan;
    private String tenTaiKhoan;
    private String email;
    private String soDienThoai;
    private Instant ngayTao;
    private Instant ngayCapNhat;
    private Boolean trangThai;
    private Integer tongSoLuong;
    private BigDecimal tongTien;
    private List<GioHangChiTietResponse> chiTietList;
}
