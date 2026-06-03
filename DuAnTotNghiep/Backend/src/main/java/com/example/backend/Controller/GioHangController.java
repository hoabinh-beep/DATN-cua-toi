package com.example.backend.Controller;

import com.example.backend.Request.AddToCartRequest;
import com.example.backend.Request.UpdateCartItemRequest;
import com.example.backend.Response.GioHangResponse;
import com.example.backend.Service.GioHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shop-ban-quan-ao/gio-hang")
@CrossOrigin(origins = "*")
public class GioHangController {
    @Autowired
    private GioHangService gioHangService;

    @GetMapping("/page")
    public List<GioHangResponse> phanTrang(@RequestParam(value = "pageNo", defaultValue = "0") Integer pageNo,
                                           @RequestParam(value = "pageSize", defaultValue = "5") Integer pageSize) {
        return gioHangService.phanTrangGioHang(pageNo, pageSize).getContent();
    }

    @GetMapping("/detail/{idGioHang}")
    public GioHangResponse detail(@PathVariable Integer idGioHang) {
        return gioHangService.detailGioHang(idGioHang);
    }

    @GetMapping("/khach-hang/{idKhachHang}")
    public GioHangResponse detailTheoKhachHang(@PathVariable Integer idKhachHang) {
        return gioHangService.detailTheoKhachHang(idKhachHang);
    }

    @PostMapping("/add")
    public GioHangResponse addToCart(@RequestBody AddToCartRequest request) {
        return gioHangService.addToCart(request);
    }

    @PutMapping("/chi-tiet/update/{idGioHangChiTiet}")
    public GioHangResponse updateSoLuong(@PathVariable Integer idGioHangChiTiet,
                                         @RequestBody UpdateCartItemRequest request) {
        return gioHangService.updateSoLuong(idGioHangChiTiet, request);
    }

    @DeleteMapping("/chi-tiet/delete/{idGioHangChiTiet}")
    public void deleteItem(@PathVariable Integer idGioHangChiTiet) {
        gioHangService.deleteItem(idGioHangChiTiet);
    }

    @DeleteMapping("/clear/khach-hang/{idKhachHang}")
    public void clearCartByKhachHang(@PathVariable Integer idKhachHang) {
        gioHangService.clearCartByKhachHang(idKhachHang);
    }

    @DeleteMapping("/clear/{idKhachHang}")
    public void clearCart(@PathVariable Integer idKhachHang) {
        gioHangService.clearCartByKhachHang(idKhachHang);
    }

    @DeleteMapping("/clear-gio-hang/{idGioHang}")
    public void clearCartByGioHang(@PathVariable Integer idGioHang) {
        gioHangService.clearCartByGioHang(idGioHang);
    }
}
