package com.example.backend.Repository;

import com.example.backend.Entity.GioHang;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GioHangRepository extends JpaRepository<GioHang, Integer> {
    Optional<GioHang> findFirstByIdKhachHang_IdAndTrangThaiOrderByIdDesc(Integer idKhachHang, Boolean trangThai);

    Page<GioHang> findAllByOrderByIdDesc(Pageable pageable);
}
