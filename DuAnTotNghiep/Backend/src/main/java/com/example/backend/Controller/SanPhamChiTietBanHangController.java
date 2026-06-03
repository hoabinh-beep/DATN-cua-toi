package com.example.backend.Controller;

import com.example.backend.Repository.SanPhamChiTietRepository;
import com.example.backend.Response.SanPhamChiTietBanHangResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shop-ban-quan-ao/san-pham-chi-tiet")
@CrossOrigin(origins = "*")
public class SanPhamChiTietBanHangController {
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @GetMapping("/ban-hang")
    public List<SanPhamChiTietBanHangResponse> getSanPhamBanHang() {
        return sanPhamChiTietRepository.getSanPhamBanHang();
    }
}
