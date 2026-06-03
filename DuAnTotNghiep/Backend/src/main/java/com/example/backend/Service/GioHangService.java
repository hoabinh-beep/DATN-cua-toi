package com.example.backend.Service;

import com.example.backend.Request.AddToCartRequest;
import com.example.backend.Request.UpdateCartItemRequest;
import com.example.backend.Response.GioHangResponse;
import org.springframework.data.domain.Page;

public interface GioHangService {
    Page<GioHangResponse> phanTrangGioHang(Integer pageNo, Integer pageSize);
    GioHangResponse detailGioHang(Integer idGioHang);
    GioHangResponse detailTheoKhachHang(Integer idKhachHang);
    GioHangResponse addToCart(AddToCartRequest request);
    GioHangResponse updateSoLuong(Integer idGioHangChiTiet, UpdateCartItemRequest request);
    void deleteItem(Integer idGioHangChiTiet);
    void clearCartByKhachHang(Integer idKhachHang);
    void clearCartByGioHang(Integer idGioHang);
}
