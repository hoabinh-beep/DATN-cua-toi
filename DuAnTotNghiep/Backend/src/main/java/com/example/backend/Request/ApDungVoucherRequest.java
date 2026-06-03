package com.example.backend.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ApDungVoucherRequest {
    private Integer idKhachHang;
    private String maVoucher;
}
