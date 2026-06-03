package com.example.backend.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddToCartRequest {
    private Integer idKhachHang;
    private Integer idSanPhamChiTiet;
    private Integer soLuong;
}
