package com.example.backend.Service.impl;

import com.example.backend.Entity.GioHang;
import com.example.backend.Entity.GioHangChiTiet;
import com.example.backend.Entity.KhachHang;
import com.example.backend.Entity.SanPham;
import com.example.backend.Entity.SanPhamChiTiet;
import com.example.backend.Entity.TaiKhoan;
import com.example.backend.Repository.GioHangChiTietRepository;
import com.example.backend.Repository.GioHangRepository;
import com.example.backend.Repository.KhachHangRepository;
import com.example.backend.Repository.SanPhamChiTietRepository;
import com.example.backend.Request.AddToCartRequest;
import com.example.backend.Request.UpdateCartItemRequest;
import com.example.backend.Response.GioHangChiTietResponse;
import com.example.backend.Response.GioHangResponse;
import com.example.backend.Service.GioHangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class GioHangImpl implements GioHangService {
    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private GioHangChiTietRepository gioHangChiTietRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<GioHangResponse> phanTrangGioHang(Integer pageNo, Integer pageSize) {
        int currentPage = pageNo == null || pageNo < 0 ? 0 : pageNo;
        int currentSize = pageSize == null || pageSize <= 0 ? 5 : pageSize;
        return gioHangRepository.findAllByOrderByIdDesc(PageRequest.of(currentPage, currentSize)).map(this::mapGioHangToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public GioHangResponse detailGioHang(Integer idGioHang) {
        GioHang gioHang = gioHangRepository.findById(requirePositiveId(idGioHang, "ID giỏ hàng"))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng với ID: " + idGioHang));
        return mapGioHangToResponse(gioHang);
    }

    @Override
    @Transactional
    public GioHangResponse detailTheoKhachHang(Integer idKhachHang) {
        GioHang gioHang = getOrCreateActiveCart(requirePositiveId(idKhachHang, "ID khách hàng"));
        return mapGioHangToResponse(gioHang);
    }

    @Override
    @Transactional
    public GioHangResponse addToCart(AddToCartRequest request) {
        validateAddRequest(request);

        GioHang gioHang = getOrCreateActiveCart(request.getIdKhachHang());
        SanPhamChiTiet sanPhamChiTiet = getValidSanPhamChiTiet(request.getIdSanPhamChiTiet());

        GioHangChiTiet gioHangChiTiet = gioHangChiTietRepository
                .findFirstByIdGioHang_IdAndIdSanPhamChiTiet_Id(gioHang.getId(), sanPhamChiTiet.getId())
                .orElseGet(() -> {
                    GioHangChiTiet item = new GioHangChiTiet();
                    item.setIdGioHang(gioHang);
                    item.setIdSanPhamChiTiet(sanPhamChiTiet);
                    item.setSoLuong(0);
                    return item;
                });

        int soLuongMoi = gioHangChiTiet.getSoLuong() + request.getSoLuong();
        validateStock(sanPhamChiTiet, soLuongMoi);

        gioHangChiTiet.setSoLuong(soLuongMoi);
        gioHangChiTietRepository.save(gioHangChiTiet);

        gioHang.setNgayCapNhat(Instant.now());
        gioHangRepository.save(gioHang);

        return mapGioHangToResponse(gioHang);
    }

    @Override
    @Transactional
    public GioHangResponse updateSoLuong(Integer idGioHangChiTiet, UpdateCartItemRequest request) {
        if (request == null || request.getSoLuong() == null || request.getSoLuong() <= 0) {
            throw new RuntimeException("Số lượng phải lớn hơn 0");
        }

        GioHangChiTiet gioHangChiTiet = gioHangChiTietRepository.findById(requirePositiveId(idGioHangChiTiet, "ID giỏ hàng chi tiết"))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm trong giỏ hàng với ID: " + idGioHangChiTiet));

        SanPhamChiTiet sanPhamChiTiet = getValidSanPhamChiTiet(gioHangChiTiet.getIdSanPhamChiTiet().getId());
        validateStock(sanPhamChiTiet, request.getSoLuong());

        gioHangChiTiet.setSoLuong(request.getSoLuong());
        gioHangChiTietRepository.save(gioHangChiTiet);

        GioHang gioHang = gioHangChiTiet.getIdGioHang();
        gioHang.setNgayCapNhat(Instant.now());
        gioHangRepository.save(gioHang);

        return mapGioHangToResponse(gioHang);
    }

    @Override
    @Transactional
    public void deleteItem(Integer idGioHangChiTiet) {
        GioHangChiTiet gioHangChiTiet = gioHangChiTietRepository.findById(requirePositiveId(idGioHangChiTiet, "ID giỏ hàng chi tiết"))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm trong giỏ hàng với ID: " + idGioHangChiTiet));

        GioHang gioHang = gioHangChiTiet.getIdGioHang();
        gioHangChiTietRepository.delete(gioHangChiTiet);

        gioHang.setNgayCapNhat(Instant.now());
        gioHangRepository.save(gioHang);
    }

    @Override
    @Transactional
    public void clearCartByKhachHang(Integer idKhachHang) {
        GioHang gioHang = gioHangRepository
                .findFirstByIdKhachHang_IdAndTrangThaiOrderByIdDesc(requirePositiveId(idKhachHang, "ID khách hàng"), true)
                .orElse(null);
        if (gioHang == null) {
            return;
        }
        gioHangChiTietRepository.deleteByIdGioHang_Id(gioHang.getId());
        gioHang.setNgayCapNhat(Instant.now());
        gioHangRepository.save(gioHang);
    }

    @Override
    @Transactional
    public void clearCartByGioHang(Integer idGioHang) {
        GioHang gioHang = gioHangRepository.findById(requirePositiveId(idGioHang, "ID giỏ hàng"))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng với ID: " + idGioHang));
        gioHangChiTietRepository.deleteByIdGioHang_Id(gioHang.getId());
        gioHang.setNgayCapNhat(Instant.now());
        gioHangRepository.save(gioHang);
    }

    private GioHang getOrCreateActiveCart(Integer idKhachHang) {
        GioHang gioHang = gioHangRepository
                .findFirstByIdKhachHang_IdAndTrangThaiOrderByIdDesc(idKhachHang, true)
                .orElseGet(() -> {
                    KhachHang khachHang = khachHangRepository.findById(idKhachHang)
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng với ID: " + idKhachHang));
                    GioHang newCart = new GioHang();
                    newCart.setIdKhachHang(khachHang);
                    newCart.setNgayTao(Instant.now());
                    newCart.setNgayCapNhat(Instant.now());
                    newCart.setTrangThai(true);
                    return gioHangRepository.save(newCart);
                });

        KhachHang khachHang = gioHang.getIdKhachHang();
        if (khachHang.getTrangThai() != null && khachHang.getTrangThai() == 0) {
            throw new RuntimeException("Khách hàng đã ngừng hoạt động");
        }
        return gioHang;
    }

    private SanPhamChiTiet getValidSanPhamChiTiet(Integer idSanPhamChiTiet) {
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(requirePositiveId(idSanPhamChiTiet, "ID sản phẩm chi tiết"))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm chi tiết với ID: " + idSanPhamChiTiet));
        if (sanPhamChiTiet.getTrangThai() != null && !sanPhamChiTiet.getTrangThai()) {
            throw new RuntimeException("Sản phẩm chi tiết đã ngừng bán");
        }
        SanPham sanPham = sanPhamChiTiet.getIdSanPham();
        if (sanPham != null && sanPham.getTrangThai() != null && !sanPham.getTrangThai()) {
            throw new RuntimeException("Sản phẩm đã ngừng bán");
        }
        return sanPhamChiTiet;
    }

    private void validateAddRequest(AddToCartRequest request) {
        if (request == null) {
            throw new RuntimeException("Dữ liệu thêm giỏ hàng không được để trống");
        }
        requirePositiveId(request.getIdKhachHang(), "ID khách hàng");
        requirePositiveId(request.getIdSanPhamChiTiet(), "ID sản phẩm chi tiết");
        if (request.getSoLuong() == null || request.getSoLuong() <= 0) {
            throw new RuntimeException("Số lượng phải lớn hơn 0");
        }
    }

    private void validateStock(SanPhamChiTiet sanPhamChiTiet, Integer soLuongCanMua) {
        int soLuongTon = sanPhamChiTiet.getSoLuongTon() == null ? 0 : sanPhamChiTiet.getSoLuongTon();
        if (soLuongCanMua > soLuongTon) {
            throw new RuntimeException("Số lượng trong kho không đủ. Tồn kho hiện tại: " + soLuongTon);
        }
    }

    private GioHangResponse mapGioHangToResponse(GioHang gioHang) {
        List<GioHangChiTietResponse> chiTietList = gioHangChiTietRepository
                .findByIdGioHang_IdOrderByIdDesc(gioHang.getId())
                .stream()
                .map(this::mapChiTietToResponse)
                .toList();

        int tongSoLuong = chiTietList.stream()
                .mapToInt(item -> item.getSoLuong() == null ? 0 : item.getSoLuong())
                .sum();

        BigDecimal tongTien = chiTietList.stream()
                .map(item -> item.getThanhTien() == null ? BigDecimal.ZERO : item.getThanhTien())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        KhachHang khachHang = gioHang.getIdKhachHang();
        TaiKhoan taiKhoan = khachHang.getIdTaiKhoan();

        return new GioHangResponse(
                gioHang.getId(),
                khachHang.getId(),
                khachHang.getMaKhachHang(),
                khachHang.getHoTen(),
                taiKhoan == null ? null : taiKhoan.getId(),
                taiKhoan == null ? null : taiKhoan.getTenTaiKhoan(),
                taiKhoan == null ? null : taiKhoan.getEmail(),
                taiKhoan == null ? null : taiKhoan.getSoDienThoai(),
                gioHang.getNgayTao(),
                gioHang.getNgayCapNhat(),
                gioHang.getTrangThai(),
                tongSoLuong,
                tongTien,
                chiTietList
        );
    }

    private GioHangChiTietResponse mapChiTietToResponse(GioHangChiTiet gioHangChiTiet) {
        SanPhamChiTiet spct = gioHangChiTiet.getIdSanPhamChiTiet();
        BigDecimal giaBan = spct.getGiaBan() == null ? BigDecimal.ZERO : spct.getGiaBan();
        int soLuong = gioHangChiTiet.getSoLuong() == null ? 0 : gioHangChiTiet.getSoLuong();
        BigDecimal thanhTien = giaBan.multiply(BigDecimal.valueOf(soLuong));

        return new GioHangChiTietResponse(
                gioHangChiTiet.getId(),
                gioHangChiTiet.getIdGioHang().getId(),
                spct.getId(),
                spct.getIdSanPham() == null ? null : spct.getIdSanPham().getId(),
                spct.getMaSanPhamChiTiet(),
                spct.getTenSanPhamChiTiet(),
                spct.getIdSanPham() == null ? null : spct.getIdSanPham().getTenSanPham(),
                spct.getIdMauSac() == null ? null : spct.getIdMauSac().getTenMauSac(),
                spct.getIdKichThuoc() == null ? null : spct.getIdKichThuoc().getTenKichThuoc(),
                giaBan,
                soLuong,
                thanhTien,
                spct.getSoLuongTon(),
                spct.getTrangThai()
        );
    }

    private Integer requirePositiveId(Integer id, String fieldName) {
        if (id == null || id <= 0) {
            throw new RuntimeException(fieldName + " không hợp lệ");
        }
        return id;
    }
}
