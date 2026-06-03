package com.example.backend.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ApDungVoucherResponse {
    private Boolean hopLe;
    private Integer idVoucher;
    private String maVoucher;
    private String tenVoucher;
    private String loaiGiamGia;
    private BigDecimal giaTriGiam;
    private BigDecimal tongTienHang;
    private BigDecimal phiVanChuyen;
    private BigDecimal soTienGiam;
    private BigDecimal tongThanhToan;
    private String message;
}
