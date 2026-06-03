package com.example.backend.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

@Getter
@Setter
@Entity
@Table(name = "dia_chi_khach_hang")
public class DiaChiKhachHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_khach_hang", nullable = false)
    private KhachHang idKhachHang;

    @Size(max = 20)
    @NotNull
    @Column(name = "ma_dia_chi", nullable = false, length = 20)
    private String maDiaChi;

    @Size(max = 15)
    @NotNull
    @Column(name = "so_dien_thoai", nullable = false, length = 15)
    private String soDienThoai;

    @Size(max = 100)
    @NotNull
    @Nationalized
    @Column(name = "thanh_pho", nullable = false, length = 100)
    private String thanhPho;

    @Size(max = 100)
    @NotNull
    @Nationalized
    @Column(name = "quan", nullable = false, length = 100)
    private String quan;

    @Size(max = 100)
    @NotNull
    @Nationalized
    @Column(name = "phuong", nullable = false, length = 100)
    private String phuong;

    @Size(max = 255)
    @NotNull
    @Nationalized
    @Column(name = "dia_chi_cu_the", nullable = false, length = 255)
    private String diaChiCuThe;

    @ColumnDefault("0")
    @Column(name = "mac_dinh")
    private Boolean macDinh;

    @ColumnDefault("1")
    @Column(name = "trang_thai")
    private Integer trangThai;
}
