package com.example.backend.Service;

import com.example.backend.Request.ApDungVoucherRequest;
import com.example.backend.Request.CheckoutRequest;
import com.example.backend.Response.ApDungVoucherResponse;
import com.example.backend.Response.CheckoutResponse;

public interface ThanhToanGioHangService {
    ApDungVoucherResponse apDungVoucher(ApDungVoucherRequest request);
    CheckoutResponse thanhToan(CheckoutRequest request);
}
