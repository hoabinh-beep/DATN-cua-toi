package com.example.backend.Controller;

import com.example.backend.Request.ApDungVoucherRequest;
import com.example.backend.Request.CheckoutRequest;
import com.example.backend.Response.ApDungVoucherResponse;
import com.example.backend.Response.CheckoutResponse;
import com.example.backend.Service.ThanhToanGioHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shop-ban-quan-ao/thanh-toan-gio-hang")
@CrossOrigin(origins = "*")
public class ThanhToanGioHangController {
    @Autowired
    private ThanhToanGioHangService thanhToanGioHangService;

    @PostMapping("/ap-dung-voucher")
    public ApDungVoucherResponse apDungVoucher(@RequestBody ApDungVoucherRequest request) {
        return thanhToanGioHangService.apDungVoucher(request);
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout(@RequestBody CheckoutRequest request) {
        return thanhToanGioHangService.thanhToan(request);
    }
}
