package com.example.backend.Repository;

import com.example.backend.Entity.GioHangChiTiet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GioHangChiTietRepository extends JpaRepository<GioHangChiTiet, Integer> {
    List<GioHangChiTiet> findByIdGioHang_IdOrderByIdDesc(Integer idGioHang);

    Optional<GioHangChiTiet> findFirstByIdGioHang_IdAndIdSanPhamChiTiet_Id(Integer idGioHang, Integer idSanPhamChiTiet);

    void deleteByIdGioHang_Id(Integer idGioHang);
}
