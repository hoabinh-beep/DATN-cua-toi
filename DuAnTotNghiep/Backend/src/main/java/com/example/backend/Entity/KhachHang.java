package com.example.backend.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "khach_hang")
public class KhachHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

<<<<<<< HEAD
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tai_khoan")
    private TaiKhoan taiKhoan;

    @Size(max = 50)
    @NotNull
    @Nationalized
    @Column(name = "ma_khach_hang", nullable = false, length = 50)
    private String maKhachHang;

    @Size(max = 150)
=======
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tai_khoan", nullable = false)
    private TaiKhoan idTaiKhoan;

    @Size(max = 20)
    @NotNull
    @Column(name = "ma_khach_hang", nullable = false, length = 20)
    private String maKhachHang;

    @Size(max = 100)
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989
    @NotNull
    @Nationalized
    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

<<<<<<< HEAD
    @Size(max = 20)
    @NotNull
    @Nationalized
    @Column(name = "so_dien_thoai", nullable = false, length = 20)
    private String soDienThoai;

=======
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989
    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

<<<<<<< HEAD
    @Size(max = 50)
    @Nationalized
    @Column(name = "hang_thanh_vien", length = 50)
    private String hangThanhVien;

    @Size(max = 255)
    @Nationalized
    @Column(name = "dia_chi")
    private String diaChi;

    @ColumnDefault("0")
    @Column(name = "so_lan_mua")
    private Integer soLanMua;

    @Column(name = "ngay_mua_cuoi")
    private Instant ngayMuaCuoi;

    @Size(max = 255)
    @Nationalized
    @Column(name = "anh")
    private String anh;

=======
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989
    @Column(name = "gioi_tinh")
    private Boolean gioiTinh;

    @ColumnDefault("getdate()")
    @Column(name = "ngay_tao")
    private Instant ngayTao;

    @Column(name = "ngay_cap_nhat")
    private Instant ngayCapNhat;

    @Size(max = 100)
    @Nationalized
<<<<<<< HEAD
    @Column(name = "nguoi_tao", length = 100)
    private String nguoiTao;

    @Size(max = 100)
    @Nationalized
    @Column(name = "nguoi_cap_nhat", length = 100)
    private String nguoiCapNhat;

    @ColumnDefault("0")
    @Column(name = "trang_thai_xoa")
    private Boolean trangThaiXoa;
=======
    @Column(name = "anh")
    private String anh;
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989

    @ColumnDefault("getdate()")
    @Column(name = "ngay_tao")
    private Instant ngayTao;

    @ColumnDefault("getdate()")
    @Column(name = "ngay_cap_nhat")
    private Instant ngayCapNhat;

    @ColumnDefault("1")
    @Column(name = "trang_thai")
    private Integer trangThai;
}
