package com.example.backend.Repository;

import com.example.backend.Entity.SanPhamChiTiet;
import com.example.backend.Response.SanPhamChiTietBanHangResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
<<<<<<< HEAD
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet,Integer> {
=======

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, Integer> {
    @Query("""
        select spct
        from SanPhamChiTiet spct
        where spct.trangThai = true
          and spct.soLuongTon > 0
    """)
    List<SanPhamChiTiet> getAllClient();
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989

    // LIST PRODUCT - 1 SPCT đại diện
    @Query("""
<<<<<<< HEAD
    select spct
    from SanPhamChiTiet spct
    where spct.trangThai = true
    and spct.id in (
        select min(s.id)
        from SanPhamChiTiet s
        group by s.idSanPham.id
    )
    """)
    List<SanPhamChiTiet> findRepresentativeSpct();

    // THUMBNAIL
    @Query("""
    select ha.idSanPhamChiTiet.id, ha.link
    from HinhAnh ha
    where ha.laAnhChinh = true
    """)
    List<Object[]> getThumbnailImages();

    // DETAIL VARIANTS
    @Query("""
    select spct
    from SanPhamChiTiet spct
    where spct.idSanPham.id = :idSanPham
    and spct.trangThai = true
=======
        select spct
        from SanPhamChiTiet spct
        where spct.idSanPham.id = :idSanPham
          and spct.trangThai = true
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989
    """)
    List<SanPhamChiTiet> findVariantsByProduct(@Param("idSanPham") Integer idSanPham);

    // DETAIL IMAGES
    @Query("""
<<<<<<< HEAD
    select ha.link
    from HinhAnh ha
    where ha.idSanPhamChiTiet.idSanPham.id = :idSanPham
    order by ha.id asc
    """)
    List<String> getImagesByProduct(@Param("idSanPham") Integer idSanPham);

    @Query("""
select ha.idSanPhamChiTiet.id, ha.link
from HinhAnh ha
""")
    List<Object[]> getAllImages();

    @Query("""
select ha.link
from HinhAnh ha
""")
    List<String> getAllImagesFlat();
=======
        select spct
        from SanPhamChiTiet spct
        where spct.idSanPham.id = :idSanPham
    """)
    List<SanPhamChiTiet> findBySanPham(@Param("idSanPham") Integer idSanPham);

    @Query("""
        select ha.idSanPhamChiTiet.id, ha.link
        from HinhAnh ha
        where ha.laAnhChinh = true
          and ha.trangThai = true
    """)
    List<Object[]> getAllImages();

    @Query("""
        select ha.link
        from HinhAnh ha
        where ha.idSanPhamChiTiet.id = :id
          and ha.trangThai = true
        order by ha.id asc
    """)
    List<String> getAllImages(@Param("id") Integer id);

    SanPhamChiTiet findFirstByIdSanPham_Id(Integer idSanPham);
>>>>>>> e9014a02a700fb9be988a66aaa373de9bdf89989

    @Query("""
        SELECT NEW com.example.backend.Response.SanPhamChiTietBanHangResponse(
            spct.id,
            spct.idSanPham.id,
            spct.maSanPhamChiTiet,
            spct.tenSanPhamChiTiet,
            spct.idSanPham.tenSanPham,
            spct.idSanPham.idDanhMuc.id,
            spct.idSanPham.idDanhMuc.tenDanhMuc,
            spct.idMauSac.tenMauSac,
            spct.idKichThuoc.tenKichThuoc,
            spct.idSanPham.idChatLieu.tenChatLieu,
            spct.idSanPham.idThuongHieu.tenThuongHieu,
            spct.giaBan,
            spct.soLuongTon,
            spct.trangThai
        )
        FROM SanPhamChiTiet spct
        WHERE spct.trangThai = true
          AND spct.soLuongTon > 0
          AND spct.idSanPham.trangThai = true
        ORDER BY spct.id DESC
    """)
    List<SanPhamChiTietBanHangResponse> getSanPhamBanHang();
}
