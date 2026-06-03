package com.example.backend.Service.impl;

import com.example.backend.Entity.DiaChiKhachHang;
import com.example.backend.Entity.GioHang;
import com.example.backend.Entity.GioHangChiTiet;
import com.example.backend.Entity.HoaDon;
import com.example.backend.Entity.HoaDonChiTiet;
import com.example.backend.Entity.HoaDonVoucher;
import com.example.backend.Entity.KhachHang;
import com.example.backend.Entity.SanPhamChiTiet;
import com.example.backend.Entity.TaiKhoan;
import com.example.backend.Entity.Voucher;
import com.example.backend.Repository.DiaChiKhachHangRepository;
import com.example.backend.Repository.GioHangChiTietRepository;
import com.example.backend.Repository.GioHangRepository;
import com.example.backend.Repository.HoaDonChiTietRepository;
import com.example.backend.Repository.HoaDonRepository;
import com.example.backend.Repository.HoaDonVoucherRepository;
import com.example.backend.Repository.KhachHangRepository;
import com.example.backend.Repository.SanPhamChiTietRepository;
import com.example.backend.Repository.VoucherRepository;
import com.example.backend.Request.ApDungVoucherRequest;
import com.example.backend.Request.CheckoutRequest;
import com.example.backend.Response.ApDungVoucherResponse;
import com.example.backend.Response.CheckoutResponse;
import com.example.backend.Response.HoaDonChiTietResponse;
import com.example.backend.Response.HoaDonResponse;
import com.example.backend.Service.ThanhToanGioHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ThanhToanGioHangImpl implements ThanhToanGioHangService {
    private static final String LOAI_PHAN_TRAM = "phan_tram";
    private static final String LOAI_TIEN_MAT = "tien_mat";

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private GioHangChiTietRepository gioHangChiTietRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

    @Autowired
    private HoaDonVoucherRepository hoaDonVoucherRepository;

    @Autowired
    private DiaChiKhachHangRepository diaChiKhachHangRepository;

    @Override
    @Transactional(readOnly = true)
    public ApDungVoucherResponse apDungVoucher(ApDungVoucherRequest request) {
        if (request == null) {
            throw new RuntimeException("Dữ liệu áp voucher không được để trống");
        }
        Integer idKhachHang = requirePositiveId(request.getIdKhachHang(), "ID khách hàng");
        GioHang gioHang = getActiveCart(idKhachHang);
        List<GioHangChiTiet> items = getCartItems(gioHang);
        BigDecimal tongTienHang = calculateCartTotal(items);
        BigDecimal phiVanChuyen = BigDecimal.ZERO;
        return calculateVoucher(request.getMaVoucher(), tongTienHang, phiVanChuyen, true);
    }

    @Override
    @Transactional
    public CheckoutResponse thanhToan(CheckoutRequest request) {
        if (request == null) {
            throw new RuntimeException("Dữ liệu thanh toán không được để trống");
        }

        Integer idKhachHang = requirePositiveId(request.getIdKhachHang(), "ID khách hàng");
        KhachHang khachHang = khachHangRepository.findById(idKhachHang)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng với ID: " + idKhachHang));

        if (khachHang.getTrangThai() != null && khachHang.getTrangThai() == 0) {
            throw new RuntimeException("Khách hàng đã ngừng hoạt động");
        }

        GioHang gioHang = getActiveCart(idKhachHang);
        List<GioHangChiTiet> items = getCartItems(gioHang);

        for (GioHangChiTiet item : items) {
            SanPhamChiTiet spct = item.getIdSanPhamChiTiet();
            validateProductForCheckout(spct, item.getSoLuong());
        }

        BigDecimal tongTienHang = calculateCartTotal(items);
        BigDecimal phiVanChuyen = defaultMoney(request.getPhiVanChuyen());
        if (phiVanChuyen.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Phí vận chuyển không được âm");
        }

        ApDungVoucherResponse voucherResponse = calculateVoucher(request.getMaVoucher(), tongTienHang, phiVanChuyen, false);
        BigDecimal tongGiamGia = voucherResponse.getSoTienGiam() == null ? BigDecimal.ZERO : voucherResponse.getSoTienGiam();
        BigDecimal tongThanhToan = tongTienHang.add(phiVanChuyen).subtract(tongGiamGia);
        if (tongThanhToan.compareTo(BigDecimal.ZERO) < 0) {
            tongThanhToan = BigDecimal.ZERO;
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setIdKhachHang(khachHang);
        hoaDon.setMaHoaDon(generateMaHoaDon());
        hoaDon.setTongTienHang(tongTienHang);
        hoaDon.setTongGiamGia(tongGiamGia);
        hoaDon.setPhiVanChuyen(phiVanChuyen);
        hoaDon.setTongThanhToan(tongThanhToan);
        applyReceiverInfo(request, khachHang, hoaDon);
        hoaDon.setLoaiHoaDon(isBlank(request.getLoaiHoaDon()) ? "online" : request.getLoaiHoaDon().trim());
        hoaDon.setTrangThai("cho_xac_nhan");
        hoaDon.setGhiChu(request.getGhiChu());
        hoaDon.setNgayTao(Instant.now());
        hoaDon.setNgayCapNhat(Instant.now());
        hoaDon = hoaDonRepository.save(hoaDon);

        List<HoaDonChiTietResponse> chiTietResponses = new ArrayList<>();
        for (GioHangChiTiet item : items) {
            SanPhamChiTiet spct = item.getIdSanPhamChiTiet();
            BigDecimal donGia = spct.getGiaBan() == null ? BigDecimal.ZERO : spct.getGiaBan();
            BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(item.getSoLuong()));

            HoaDonChiTiet hoaDonChiTiet = new HoaDonChiTiet();
            hoaDonChiTiet.setIdHoaDon(hoaDon);
            hoaDonChiTiet.setIdSanPhamChiTiet(spct);
            hoaDonChiTiet.setSoLuong(item.getSoLuong());
            hoaDonChiTiet.setDonGia(donGia);
            hoaDonChiTiet.setThanhTien(thanhTien);
            hoaDonChiTiet = hoaDonChiTietRepository.save(hoaDonChiTiet);

            spct.setSoLuongTon(spct.getSoLuongTon() - item.getSoLuong());
            spct.setNgayCapNhat(Instant.now());
            sanPhamChiTietRepository.save(spct);

            chiTietResponses.add(mapHoaDonChiTiet(hoaDonChiTiet));
        }

        if (voucherResponse.getIdVoucher() != null && tongGiamGia.compareTo(BigDecimal.ZERO) > 0) {
            Voucher voucher = voucherRepository.findById(voucherResponse.getIdVoucher())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy voucher đã áp dụng"));
            voucher.setSoLuongDaDung(defaultInt(voucher.getSoLuongDaDung()) + 1);
            voucher.setNgayCapNhat(LocalDateTime.now());
            voucherRepository.save(voucher);

            HoaDonVoucher hoaDonVoucher = new HoaDonVoucher();
            hoaDonVoucher.setIdHoaDon(hoaDon);
            hoaDonVoucher.setIdVoucher(voucher);
            hoaDonVoucher.setSoTienGiam(tongGiamGia);
            hoaDonVoucherRepository.save(hoaDonVoucher);
        }

        gioHangChiTietRepository.deleteByIdGioHang_Id(gioHang.getId());
        gioHang.setTrangThai(false);
        gioHang.setNgayCapNhat(Instant.now());
        gioHangRepository.save(gioHang);

        voucherResponse.setTongTienHang(tongTienHang);
        voucherResponse.setPhiVanChuyen(phiVanChuyen);
        voucherResponse.setSoTienGiam(tongGiamGia);
        voucherResponse.setTongThanhToan(tongThanhToan);

        return new CheckoutResponse(mapHoaDon(hoaDon), voucherResponse, chiTietResponses);
    }

    private void applyReceiverInfo(CheckoutRequest request, KhachHang khachHang, HoaDon hoaDon) {
        TaiKhoan taiKhoan = khachHang.getIdTaiKhoan();
        DiaChiKhachHang diaChi = diaChiKhachHangRepository
                .findFirstByIdKhachHang_IdAndMacDinhAndTrangThaiOrderByIdDesc(khachHang.getId(), true, 1)
                .orElse(null);

        hoaDon.setTenNguoiNhan(isBlank(request.getTenNguoiNhan()) ? khachHang.getHoTen() : request.getTenNguoiNhan().trim());
        hoaDon.setSoDienThoaiNguoiNhan(isBlank(request.getSoDienThoaiNguoiNhan())
                ? (taiKhoan == null ? null : taiKhoan.getSoDienThoai())
                : request.getSoDienThoaiNguoiNhan().trim());

        if (!isBlank(request.getDiaChiGiaoHang())) {
            hoaDon.setDiaChiGiaoHang(request.getDiaChiGiaoHang().trim());
        } else if (diaChi != null) {
            hoaDon.setDiaChiGiaoHang(String.join(", ",
                    diaChi.getDiaChiCuThe(),
                    diaChi.getPhuong(),
                    diaChi.getQuan(),
                    diaChi.getThanhPho()
            ));
        }
    }

    private ApDungVoucherResponse calculateVoucher(String maVoucher, BigDecimal tongTienHang, BigDecimal phiVanChuyen, boolean throwError) {
        BigDecimal tongThanhToanTruocGiam = tongTienHang.add(phiVanChuyen);
        if (isBlank(maVoucher)) {
            return new ApDungVoucherResponse(false, null, null, null, null, null, tongTienHang, phiVanChuyen, BigDecimal.ZERO, tongThanhToanTruocGiam, "Chưa áp dụng voucher");
        }

        Voucher voucher = voucherRepository.findByMaVoucherIgnoreCase(maVoucher.trim())
                .orElse(null);
        if (voucher == null) {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Mã voucher không tồn tại");
        }

        LocalDateTime now = LocalDateTime.now();
        if (voucher.getTrangThai() == null || voucher.getTrangThai() != 1) {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Voucher không hoạt động");
        }
        if (voucher.getNgayBatDau() != null && now.isBefore(voucher.getNgayBatDau())) {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Voucher chưa đến thời gian sử dụng");
        }
        if (voucher.getNgayKetThuc() != null && now.isAfter(voucher.getNgayKetThuc())) {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Voucher đã hết hạn");
        }
        if (defaultInt(voucher.getSoLuongDaDung()) >= defaultInt(voucher.getSoLuong())) {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Voucher đã hết số lượng");
        }
        BigDecimal donToiThieu = defaultMoney(voucher.getGiaTriDonHangToiThieu());
        if (tongTienHang.compareTo(donToiThieu) < 0) {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Đơn hàng chưa đạt giá trị tối thiểu " + donToiThieu);
        }

        BigDecimal soTienGiam;
        if (LOAI_PHAN_TRAM.equals(voucher.getLoaiGiamGia())) {
            soTienGiam = tongTienHang.multiply(voucher.getGiaTriGiam())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (voucher.getGiaTriGiamToiDa() != null && soTienGiam.compareTo(voucher.getGiaTriGiamToiDa()) > 0) {
                soTienGiam = voucher.getGiaTriGiamToiDa();
            }
        } else if (LOAI_TIEN_MAT.equals(voucher.getLoaiGiamGia())) {
            soTienGiam = voucher.getGiaTriGiam();
        } else {
            return invalidVoucher(throwError, tongTienHang, phiVanChuyen, "Loại voucher không hợp lệ");
        }

        if (soTienGiam.compareTo(tongTienHang) > 0) {
            soTienGiam = tongTienHang;
        }
        if (soTienGiam.compareTo(BigDecimal.ZERO) < 0) {
            soTienGiam = BigDecimal.ZERO;
        }

        return new ApDungVoucherResponse(
                true,
                voucher.getId(),
                voucher.getMaVoucher(),
                voucher.getTenVoucher(),
                voucher.getLoaiGiamGia(),
                voucher.getGiaTriGiam(),
                tongTienHang,
                phiVanChuyen,
                soTienGiam,
                tongTienHang.add(phiVanChuyen).subtract(soTienGiam),
                "Áp dụng voucher thành công"
        );
    }

    private ApDungVoucherResponse invalidVoucher(boolean throwError, BigDecimal tongTienHang, BigDecimal phiVanChuyen, String message) {
        if (throwError) {
            throw new RuntimeException(message);
        }
        return new ApDungVoucherResponse(false, null, null, null, null, null, tongTienHang, phiVanChuyen, BigDecimal.ZERO, tongTienHang.add(phiVanChuyen), message);
    }

    private GioHang getActiveCart(Integer idKhachHang) {
        return gioHangRepository.findFirstByIdKhachHang_IdAndTrangThaiOrderByIdDesc(idKhachHang, true)
                .orElseThrow(() -> new RuntimeException("Khách hàng chưa có giỏ hàng hoạt động"));
    }

    private List<GioHangChiTiet> getCartItems(GioHang gioHang) {
        List<GioHangChiTiet> items = gioHangChiTietRepository.findByIdGioHang_IdOrderByIdDesc(gioHang.getId());
        if (items.isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống");
        }
        return items;
    }

    private BigDecimal calculateCartTotal(List<GioHangChiTiet> items) {
        return items.stream()
                .map(item -> {
                    BigDecimal giaBan = item.getIdSanPhamChiTiet().getGiaBan() == null ? BigDecimal.ZERO : item.getIdSanPhamChiTiet().getGiaBan();
                    return giaBan.multiply(BigDecimal.valueOf(item.getSoLuong()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateProductForCheckout(SanPhamChiTiet spct, Integer soLuongMua) {
        if (spct == null) {
            throw new RuntimeException("Sản phẩm trong giỏ hàng không hợp lệ");
        }
        if (spct.getTrangThai() != null && !spct.getTrangThai()) {
            throw new RuntimeException("Sản phẩm " + spct.getMaSanPhamChiTiet() + " đã ngừng bán");
        }
        if (spct.getIdSanPham() != null && spct.getIdSanPham().getTrangThai() != null && !spct.getIdSanPham().getTrangThai()) {
            throw new RuntimeException("Sản phẩm " + spct.getIdSanPham().getTenSanPham() + " đã ngừng bán");
        }
        int tonKho = spct.getSoLuongTon() == null ? 0 : spct.getSoLuongTon();
        if (soLuongMua == null || soLuongMua <= 0) {
            throw new RuntimeException("Số lượng mua không hợp lệ");
        }
        if (soLuongMua > tonKho) {
            throw new RuntimeException("Sản phẩm " + spct.getMaSanPhamChiTiet() + " chỉ còn " + tonKho + " sản phẩm");
        }
    }

    private String generateMaHoaDon() {
        String base = "HD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String maHoaDon = base;
        int index = 1;
        while (hoaDonRepository.existsByMaHoaDon(maHoaDon)) {
            maHoaDon = base + index;
            index++;
        }
        return maHoaDon;
    }

    private HoaDonResponse mapHoaDon(HoaDon hoaDon) {
        KhachHang khachHang = hoaDon.getIdKhachHang();
        return new HoaDonResponse(
                hoaDon.getId(),
                khachHang == null ? null : khachHang.getId(),
                khachHang == null ? null : khachHang.getMaKhachHang(),
                khachHang == null ? null : khachHang.getHoTen(),
                hoaDon.getMaHoaDon(),
                hoaDon.getTongTienHang(),
                hoaDon.getTongGiamGia(),
                hoaDon.getPhiVanChuyen(),
                hoaDon.getTongThanhToan(),
                hoaDon.getTenNguoiNhan(),
                hoaDon.getSoDienThoaiNguoiNhan(),
                hoaDon.getDiaChiGiaoHang(),
                hoaDon.getLoaiHoaDon(),
                hoaDon.getTrangThai(),
                hoaDon.getGhiChu(),
                hoaDon.getNgayTao(),
                hoaDon.getNgayCapNhat()
        );
    }

    private HoaDonChiTietResponse mapHoaDonChiTiet(HoaDonChiTiet chiTiet) {
        SanPhamChiTiet spct = chiTiet.getIdSanPhamChiTiet();
        return new HoaDonChiTietResponse(
                chiTiet.getId(),
                chiTiet.getIdHoaDon().getId(),
                spct.getId(),
                spct.getMaSanPhamChiTiet(),
                spct.getIdSanPham() == null ? null : spct.getIdSanPham().getTenSanPham(),
                spct.getIdMauSac() == null ? null : spct.getIdMauSac().getTenMauSac(),
                spct.getIdKichThuoc() == null ? null : spct.getIdKichThuoc().getTenKichThuoc(),
                chiTiet.getSoLuong(),
                chiTiet.getDonGia(),
                chiTiet.getThanhTien()
        );
    }

    private Integer requirePositiveId(Integer id, String fieldName) {
        if (id == null || id <= 0) {
            throw new RuntimeException(fieldName + " không hợp lệ");
        }
        return id;
    }

    private BigDecimal defaultMoney(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
