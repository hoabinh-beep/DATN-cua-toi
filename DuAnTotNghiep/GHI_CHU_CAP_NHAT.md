# Ghi chú cập nhật

## 1. Database

File SQL sử dụng:

- `DuAnTotNghiep/DBShopQuanAo.sql`

Khi chạy file SQL, database cũ cùng tên sẽ được xóa và tạo lại để dữ liệu test sạch.

Database được tạo tên:

- `shop_quan_ao`

Backend đã cấu hình kết nối tới database này trong:

- `Backend/src/main/resources/application.properties`

Các bảng nghiệp vụ đã có đủ:

- `khach_hang`
- `tai_khoan`
- `gio_hang`
- `gio_hang_chi_tiet`
- `voucher`
- `hoa_don`
- `hoa_don_chi_tiet`
- `hoa_don_voucher`

Các ràng buộc quan trọng:

- Mỗi khách hàng chỉ có 1 giỏ hàng đang hoạt động.
- Một sản phẩm chi tiết không bị trùng trong cùng một giỏ hàng.
- Voucher kiểm tra loại giảm giá, giá trị giảm, thời gian, số lượng và trạng thái.
- `hoa_don_voucher` lưu đúng voucher đã áp vào hóa đơn.

## 2. Voucher

API voucher:

- `GET /api/shop-ban-quan-ao/voucher/page?pageNo=0&pageSize=5`
- `GET /api/shop-ban-quan-ao/voucher/search?keyword=vc001`
- `GET /api/shop-ban-quan-ao/voucher/detail/{id}`
- `POST /api/shop-ban-quan-ao/voucher/add`
- `PUT /api/shop-ban-quan-ao/voucher/update/{id}`
- `DELETE /api/shop-ban-quan-ao/voucher/delete/{id}`

Validation voucher:

- Mã không rỗng, không trùng.
- Tên không rỗng.
- Loại giảm giá chỉ nhận `phan_tram` hoặc `tien_mat`.
- Giá trị giảm lớn hơn 0.
- Phần trăm không vượt quá 100.
- Đơn tối thiểu và giảm tối đa không âm.
- Số lượng và số lượng đã dùng không âm.
- Số lượng đã dùng không lớn hơn số lượng.
- Ngày bắt đầu phải trước ngày kết thúc.
- Trạng thái chỉ nhận 0 hoặc 1.

## 3. Giỏ hàng

API giỏ hàng:

- `GET /api/shop-ban-quan-ao/gio-hang/khach-hang/{idKhachHang}`
- `POST /api/shop-ban-quan-ao/gio-hang/add`
- `PUT /api/shop-ban-quan-ao/gio-hang/chi-tiet/update/{idGioHangChiTiet}`
- `DELETE /api/shop-ban-quan-ao/gio-hang/chi-tiet/delete/{idGioHangChiTiet}`
- `DELETE /api/shop-ban-quan-ao/gio-hang/clear/{idKhachHang}`

Giỏ hàng hoạt động theo `idKhachHang`. Khi thêm sản phẩm, nếu sản phẩm đã có trong giỏ thì cộng dồn số lượng. Khi cập nhật hoặc thanh toán đều kiểm tra tồn kho.

## 4. Áp voucher và tạo hóa đơn

API áp voucher:

- `POST /api/shop-ban-quan-ao/thanh-toan-gio-hang/ap-dung-voucher`

Body mẫu:

```json
{
  "idKhachHang": 1,
  "maVoucher": "vc001"
}
```

API tạo hóa đơn từ giỏ hàng:

- `POST /api/shop-ban-quan-ao/thanh-toan-gio-hang/checkout`

Body mẫu:

```json
{
  "idKhachHang": 1,
  "maVoucher": "vc001",
  "phiVanChuyen": 0,
  "tenNguoiNhan": "Nguyễn Văn An",
  "soDienThoaiNguoiNhan": "0900000004",
  "diaChiGiaoHang": "Hà Nội",
  "loaiHoaDon": "online",
  "ghiChu": "Giao giờ hành chính"
}
```

Khi tạo hóa đơn thành công, hệ thống sẽ:

- Tạo bản ghi `hoa_don`.
- Tạo các dòng `hoa_don_chi_tiet` từ `gio_hang_chi_tiet`.
- Lưu voucher vào `hoa_don_voucher` nếu có áp voucher hợp lệ.
- Tăng `so_luong_da_dung` của voucher.
- Trừ tồn kho sản phẩm chi tiết.
- Xóa chi tiết giỏ hàng và đóng giỏ hàng cũ.

## 5. Frontend

Trang đã bổ sung:

- `/voucher`: quản lý voucher.
- `/gio-hang`: xem giỏ hàng, áp voucher và tạo hóa đơn.
- `/san-pham`: lấy sản phẩm từ database và thêm vào giỏ hàng theo `idKhachHang`.

Tạm thời frontend lấy khách hàng test theo:

```js
Number(localStorage.getItem('idKhachHang')) || 1
```

Khi có đăng nhập thật, chỉ cần lưu `idKhachHang` vào `localStorage` để giỏ hàng chạy theo khách đang đăng nhập.

## 6. Chạy dự án

Backend:

```bash
cd Backend
mvnw.cmd spring-boot:run
```

Frontend:

```bash
cd Frontend/vue-ShopBanQuanAo
npm install
npm run dev
```

Link test nhanh:

- `http://localhost:8080/api/shop-ban-quan-ao/voucher/page?pageNo=0&pageSize=5`
- `http://localhost:8080/api/shop-ban-quan-ao/gio-hang/khach-hang/1`
- `http://localhost:8080/api/shop-ban-quan-ao/san-pham-chi-tiet/ban-hang`
- `http://localhost:5173/voucher`
- `http://localhost:5173/gio-hang`
- `http://localhost:5173/san-pham`
