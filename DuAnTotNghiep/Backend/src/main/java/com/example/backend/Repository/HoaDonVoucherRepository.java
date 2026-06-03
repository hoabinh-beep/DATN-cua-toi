package com.example.backend.Repository;

import com.example.backend.Entity.HoaDonVoucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HoaDonVoucherRepository extends JpaRepository<HoaDonVoucher, Integer> {
    Optional<HoaDonVoucher> findFirstByIdHoaDon_Id(Integer idHoaDon);
}
