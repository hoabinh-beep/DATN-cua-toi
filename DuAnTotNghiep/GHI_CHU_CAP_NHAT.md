# Ghi chú cập nhật

## Phạm vi xử lý

Bản cập nhật này giữ nguyên cấu trúc thư mục và luồng code hiện có. Các phần chỉnh sửa tập trung vào những file liên quan trực tiếp đến:

- Giỏ hàng
- Giỏ hàng chi tiết
- Voucher
- Áp voucher khi tạo hóa đơn từ giỏ hàng
- Sản phẩm chi tiết dùng cho trang bán hàng
- Database phục vụ các bảng trên

Các module khác như nhân viên, khách hàng, sản phẩm, danh mục, màu sắc, kích thước, chất liệu, thương hiệu, đợt giảm giá, bán hàng tại quầy được giữ theo cấu trúc hiện tại. Chỉ có một số file liên quan bị chỉnh để xử lý lỗi xung đột code và đồng bộ tên trường với database.

## Database

File SQL chính:

- `DuAnTotNghiep/DBShopQuanAo.sql`

Database được tạo:

- `shop_quan_ao`

Các bảng nghiệp vụ đã có đủ:

- `gio_hang`
- `gio_hang_chi_tiet`
- `voucher`
- `hoa_don`
- `hoa_don_chi_tiet`
- `hoa_don_voucher`

Ràng buộc chính:

- Mỗi khách hàng chỉ có một giỏ hàng đang hoạt động.
- Một sản phẩm chi tiết không bị trùng trong cùng một giỏ hàng.
- Voucher kiểm tra loại giảm giá, giá trị giảm, thời gian, số lượng, số lượng đã dùng và trạng thái.
- `hoa_don_voucher` lưu voucher đã áp vào hóa đơn.

## API voucher

- `GET /api/shop-ban-quan-ao/voucher/page?pageNo=0&pageSize=5`
- `GET /api/shop-ban-quan-ao/voucher/search?keyword=vc001`
- `GET /api/shop-ban-quan-ao/voucher/detail/{id}`
- `POST /api/shop-ban-quan-ao/voucher/add`
- `PUT /api/shop-ban-quan-ao/voucher/update/{id}`
- `DELETE /api/shop-ban-quan-ao/voucher/delete/{id}`

Validation voucher:

- Mã không được rỗng và không được trùng.
- Tên không được rỗng.
- Loại giảm giá chỉ nhận `phan_tram` hoặc `tien_mat`.
- Giá trị giảm phải lớn hơn 0.
- Nếu giảm theo phần trăm thì không vượt quá 100.
- Đơn tối thiểu và giảm tối đa không âm.
- Số lượng và số lượng đã dùng không âm.
- Số lượng đã dùng không được lớn hơn số lượng.
- Ngày bắt đầu phải trước ngày kết thúc.
- Trạng thái chỉ nhận 0 hoặc 1.

## API giỏ hàng

- `GET /api/shop-ban-quan-ao/gio-hang/khach-hang/{idKhachHang}`
- `POST /api/shop-ban-quan-ao/gio-hang/add`
- `PUT /api/shop-ban-quan-ao/gio-hang/chi-tiet/update/{idGioHangChiTiet}`
- `DELETE /api/shop-ban-quan-ao/gio-hang/chi-tiet/delete/{idGioHangChiTiet}`
- `DELETE /api/shop-ban-quan-ao/gio-hang/clear/{idKhachHang}`

Giỏ hàng hoạt động theo `idKhachHang`. Khi thêm sản phẩm đã có trong giỏ thì cộng dồn số lượng. Khi cập nhật số lượng hoặc tạo hóa đơn đều kiểm tra tồn kho.

## API áp voucher và tạo hóa đơn

Áp voucher:

- `POST /api/shop-ban-quan-ao/thanh-toan-gio-hang/ap-dung-voucher`

Body mẫu:

```json
{
  "idKhachHang": 1,
  "maVoucher": "vc001"
}
```

Tạo hóa đơn từ giỏ hàng:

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

Khi tạo hóa đơn thành công:

- Tạo `hoa_don`.
- Tạo `hoa_don_chi_tiet` từ `gio_hang_chi_tiet`.
- Lưu voucher vào `hoa_don_voucher` nếu voucher hợp lệ.
- Tăng `so_luong_da_dung` của voucher.
- Trừ tồn kho sản phẩm chi tiết.
- Xóa chi tiết giỏ hàng và đóng giỏ hàng cũ.

## Frontend

Trang sử dụng:

- `/voucher`: quản lý voucher.
- `/gio-hang`: xem giỏ hàng, áp voucher và tạo hóa đơn.
- `/san-pham`: lấy sản phẩm từ database và thêm vào giỏ hàng theo `idKhachHang`.

Frontend đang lấy khách hàng test theo:

```js
Number(localStorage.getItem('idKhachHang')) || 1
```

Khi có đăng nhập, chỉ cần lưu `idKhachHang` vào `localStorage` để giỏ hàng chạy theo đúng khách hàng.

## File có bổ sung hoặc chỉnh trực tiếp

Backend:

- `Controller/GioHangController.java`
- `Controller/VoucherController.java`
- `Controller/ThanhToanGioHangController.java`
- `Controller/SanPhamChiTietBanHangController.java`
- `Entity/GioHang.java`
- `Entity/GioHangChiTiet.java`
- `Entity/Voucher.java`
- `Entity/HoaDon.java`
- `Entity/HoaDonChiTiet.java`
- `Entity/HoaDonVoucher.java`
- `Entity/KhachHang.java`
- `Repository/GioHangRepository.java`
- `Repository/GioHangChiTietRepository.java`
- `Repository/VoucherRepository.java`
- `Repository/HoaDonRepository.java`
- `Repository/HoaDonChiTietRepository.java`
- `Repository/HoaDonVoucherRepository.java`
- `Repository/SanPhamChiTietRepository.java`
- `Repository/KhachHangRepository.java`
- `Request/AddToCartRequest.java`
- `Request/UpdateCartItemRequest.java`
- `Request/VoucherRequest.java`
- `Request/ApDungVoucherRequest.java`
- `Request/CheckoutRequest.java`
- `Response/GioHangResponse.java`
- `Response/GioHangChiTietResponse.java`
- `Response/VoucherResponse.java`
- `Response/ApDungVoucherResponse.java`
- `Response/CheckoutResponse.java`
- `Service/GioHangService.java`
- `Service/VoucherService.java`
- `Service/ThanhToanGioHangService.java`
- `Service/impl/GioHangImpl.java`
- `Service/impl/VoucherImpl.java`
- `Service/impl/ThanhToanGioHangImpl.java`

Frontend:

- `router/index.js`
- `service/GioHangService.js`
- `service/VoucherService.js`
- `service/SanPhamChiTiet.js`
- `views/Users/GioHangView.vue`
- `views/Users/sanpham.vue`
- `views/Admin/VoucherView.vue`
- `layouts/NavLayout.vue`

## Cách chạy

Backend:

```bash
cd DATN-master/DuAnTotNghiep/Backend
mvnw.cmd spring-boot:run
```

Frontend:

```bash
cd DATN-master/DuAnTotNghiep/Frontend/vue-ShopBanQuanAo
npm install
npm run dev
```

Link kiểm tra nhanh:

- `http://localhost:8080/api/shop-ban-quan-ao/voucher/page?pageNo=0&pageSize=5`
- `http://localhost:8080/api/shop-ban-quan-ao/gio-hang/khach-hang/1`
- `http://localhost:8080/api/shop-ban-quan-ao/san-pham-chi-tiet/ban-hang`
- `http://localhost:5173/voucher`
- `http://localhost:5173/gio-hang`
- `http://localhost:5173/san-pham`

## Cập nhật giao diện

Các màn hình liên quan đã được tinh chỉnh lại giao diện nhưng giữ nguyên luồng xử lý và API hiện có:

- `views/Users/GioHangView.vue`: làm lại bố cục giỏ hàng, phần tổng quan, danh sách sản phẩm, khu vực áp voucher và khối tạo hóa đơn.
- `views/Admin/VoucherView.vue`: làm lại giao diện quản lý voucher, thêm thẻ thống kê, bảng dữ liệu rõ hơn, thanh tiến độ sử dụng voucher và form nhập liệu trực quan hơn.

Phần cập nhật này chỉ thay đổi giao diện frontend, không thay đổi cấu trúc backend hoặc database.
