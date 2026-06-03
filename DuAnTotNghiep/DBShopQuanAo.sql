if db_id('shop_quan_ao') is not null
begin
    alter database shop_quan_ao set single_user with rollback immediate;
    drop database shop_quan_ao;
end
go

create database shop_quan_ao
go

use shop_quan_ao
go

-- =========================
-- 1. vai_tro
-- =========================
create table vai_tro (
    id int identity(1,1) primary key,
    ma_vai_tro varchar(20) not null unique,
    ten_vai_tro nvarchar(100) not null,
    trang_thai int not null default 1
)
go

-- =========================
-- 2. tai_khoan
-- =========================
create table tai_khoan (
    id int identity(1,1) primary key,
    id_vai_tro int not null,

    ten_tai_khoan varchar(50) not null,
    email varchar(100) not null unique,
    so_dien_thoai varchar(15) not null unique,
    mat_khau varchar(255) not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai int not null default 1,

    constraint fk_tai_khoan_vai_tro
        foreign key (id_vai_tro) references vai_tro(id)
)
go

-- =========================
-- 3. khach_hang
-- =========================
create table khach_hang (
    id int identity(1,1) primary key,
    id_tai_khoan int not null unique,

    ma_khach_hang varchar(20) not null unique,
    ho_ten nvarchar(100) not null,
    ngay_sinh date,
    gioi_tinh bit,
    anh nvarchar(255),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai int not null default 1,

    constraint fk_khach_hang_tai_khoan
        foreign key (id_tai_khoan) references tai_khoan(id)
)
go

-- =========================
-- 4. dia_chi_khach_hang
-- =========================
create table dia_chi_khach_hang (
    id int identity(1,1) primary key,
    id_khach_hang int not null,

    ma_dia_chi varchar(20) not null unique,
    so_dien_thoai varchar(15) not null,

    thanh_pho nvarchar(100) not null,
    quan nvarchar(100) not null,
    phuong nvarchar(100) not null,
    dia_chi_cu_the nvarchar(255) not null,

    mac_dinh bit default 0,
    trang_thai int default 1,

    constraint fk_dia_chi_khach_hang
        foreign key (id_khach_hang) references khach_hang(id)
)
go

-- =========================
-- 5. nhan_vien
-- =========================
create table nhan_vien (
    id int identity(1,1) primary key,
    id_tai_khoan int not null unique,

    ma_nhan_vien varchar(20) not null unique,
    ho_ten nvarchar(100) not null,
    ngay_sinh date,
    dia_chi nvarchar(255),
    gioi_tinh bit,

    can_cuoc_cong_dan varchar(20) unique,
    anh nvarchar(255),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai int default 1,

    constraint fk_nhan_vien_tai_khoan
        foreign key (id_tai_khoan) references tai_khoan(id)
)
go

-- =========================
-- 6. danh_muc
-- =========================
create table danh_muc (
    id int identity(1,1) primary key,
    ma_danh_muc varchar(20) not null unique,
    ten_danh_muc nvarchar(100) not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1
)
go

-- =========================
-- 7. thuong_hieu
-- =========================
create table thuong_hieu (
    id int identity(1,1) primary key,
    ma_thuong_hieu varchar(20) not null unique,
    ten_thuong_hieu nvarchar(100) not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1
)
go

-- =========================
-- 8. chat_lieu
-- =========================
create table chat_lieu (
    id int identity(1,1) primary key,
    ma_chat_lieu varchar(20) not null unique,
    ten_chat_lieu nvarchar(100) not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1
)
go

-- =========================
-- 9. mau_sac
-- =========================
create table mau_sac (
    id int identity(1,1) primary key,
    ma_mau_sac varchar(20) not null unique,
    ten_mau_sac nvarchar(100) not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1
)
go

-- =========================
-- 10. kich_thuoc
-- =========================
create table kich_thuoc (
    id int identity(1,1) primary key,
    ma_kich_thuoc varchar(20) not null unique,
    ten_kich_thuoc nvarchar(50) not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1
)
go

-- =========================
-- 11. san_pham
-- =========================
create table san_pham (
    id int identity(1,1) primary key,

    id_danh_muc int not null,
    id_thuong_hieu int not null,
    id_chat_lieu int not null,

    ma_san_pham varchar(20) not null unique,
    ten_san_pham nvarchar(200) not null,
    mo_ta nvarchar(max),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    id_nhan_vien_tao int,
    id_nhan_vien_cap_nhat int,

    trang_thai bit default 1,

    constraint fk_san_pham_danh_muc
        foreign key (id_danh_muc) references danh_muc(id),

    constraint fk_san_pham_thuong_hieu
        foreign key (id_thuong_hieu) references thuong_hieu(id),

    constraint fk_san_pham_chat_lieu
        foreign key (id_chat_lieu) references chat_lieu(id),

    constraint fk_san_pham_nv_tao
        foreign key (id_nhan_vien_tao) references nhan_vien(id),

    constraint fk_san_pham_nv_cap_nhat
        foreign key (id_nhan_vien_cap_nhat) references nhan_vien(id)
)
go

-- =========================
-- 12. san_pham_chi_tiet
-- =========================
create table san_pham_chi_tiet (
    id int identity(1,1) primary key,

    id_san_pham int not null,
    id_mau_sac int not null,
    id_kich_thuoc int not null,

    ma_san_pham_chi_tiet varchar(30) not null unique,
    ten_san_pham_chi_tiet nvarchar(200),

    gia_nhap decimal(18,2) not null check (gia_nhap >= 0),
    gia_goc decimal(18,2) not null check (gia_goc >= 0),
    gia_ban decimal(18,2) not null check (gia_ban >= 0),

    so_luong_ton int not null default 0 check (so_luong_ton >= 0),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1,

    constraint fk_spct_san_pham
        foreign key (id_san_pham) references san_pham(id),

    constraint fk_spct_mau_sac
        foreign key (id_mau_sac) references mau_sac(id),

    constraint fk_spct_kich_thuoc
        foreign key (id_kich_thuoc) references kich_thuoc(id)
)
go

-- =========================
-- 13. hinh_anh
-- =========================
create table hinh_anh (
    id int identity(1,1) primary key,

    id_san_pham_chi_tiet int not null,

    ten_anh nvarchar(100),
    link nvarchar(500) not null,
    dinh_dang varchar(20),

    la_anh_chinh bit default 0,
    trang_thai bit default 1,

    constraint fk_hinh_anh_spct
        foreign key (id_san_pham_chi_tiet) references san_pham_chi_tiet(id)
)
go
-- =========================
-- 14. gio_hang
-- =========================
create table gio_hang (
    id int identity(1,1) primary key,

    id_khach_hang int not null,

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1,

    constraint fk_gio_hang_khach_hang
        foreign key (id_khach_hang) references khach_hang(id)
)
go

-- =========================
-- 15. gio_hang_chi_tiet
-- =========================
create table gio_hang_chi_tiet (
    id int identity(1,1) primary key,

    id_gio_hang int not null,
    id_san_pham_chi_tiet int not null,

    so_luong int not null check (so_luong > 0),

    constraint fk_ghct_gio_hang
        foreign key (id_gio_hang) references gio_hang(id),

    constraint fk_ghct_spct
        foreign key (id_san_pham_chi_tiet) references san_pham_chi_tiet(id)
)
go

create unique index ux_gio_hang_khach_hang_active
on gio_hang(id_khach_hang)
where trang_thai = 1
go

create unique index ux_gio_hang_chi_tiet_item
on gio_hang_chi_tiet(id_gio_hang, id_san_pham_chi_tiet)
go

-- =========================
-- 16. voucher
-- =========================
create table voucher (
    id int identity(1,1) primary key,

    ma_voucher varchar(30) not null unique,
    ten_voucher nvarchar(200) not null,

    loai_giam_gia varchar(20) not null
        check (loai_giam_gia in ('phan_tram', 'tien_mat')),

    gia_tri_giam decimal(18,2) not null check (gia_tri_giam > 0),

    gia_tri_don_hang_toi_thieu decimal(18,2) default 0,
    gia_tri_giam_toi_da decimal(18,2),

    so_luong int default 0 check (so_luong >= 0),
    so_luong_da_dung int default 0 check (so_luong_da_dung >= 0),

    ngay_bat_dau datetime,
    ngay_ket_thuc datetime,

    mo_ta nvarchar(max),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai int default 1,

    constraint ck_voucher_thoi_gian
        check (ngay_bat_dau is null or ngay_ket_thuc is null or ngay_bat_dau < ngay_ket_thuc),

    constraint ck_voucher_so_luong_da_dung
        check (so_luong_da_dung <= so_luong),

    constraint ck_voucher_giam_toi_da
        check (gia_tri_giam_toi_da is null or gia_tri_giam_toi_da >= 0),

    constraint ck_voucher_don_toi_thieu
        check (gia_tri_don_hang_toi_thieu >= 0)
)
go

-- =========================
-- 17. hoa_don
-- =========================
create table hoa_don (
    id int identity(1,1) primary key,

    id_khach_hang int,
    id_nhan_vien int,

    ma_hoa_don varchar(30) not null unique,

    tong_tien_hang decimal(18,2) default 0,
    tong_giam_gia decimal(18,2) default 0,
    phi_van_chuyen decimal(18,2) default 0,
    tong_thanh_toan decimal(18,2) default 0,

    ten_nguoi_nhan nvarchar(100),
    so_dien_thoai_nguoi_nhan varchar(15),
    dia_chi_giao_hang nvarchar(500),

    loai_hoa_don varchar(20)
        check (loai_hoa_don in ('online', 'tai_quay')),

    trang_thai varchar(30)
        check (trang_thai in (
            'cho_xac_nhan',
            'da_xac_nhan',
            'dang_giao',
            'da_giao',
            'da_huy'
        )),

    ghi_chu nvarchar(max),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    constraint fk_hoa_don_khach_hang
        foreign key (id_khach_hang) references khach_hang(id),

    constraint fk_hoa_don_nhan_vien
        foreign key (id_nhan_vien) references nhan_vien(id)
)
go

-- =========================
-- 18. hoa_don_chi_tiet
-- =========================
create table hoa_don_chi_tiet (
    id int identity(1,1) primary key,

    id_hoa_don int not null,
    id_san_pham_chi_tiet int not null,

    so_luong int not null check (so_luong > 0),
    don_gia decimal(18,2) not null check (don_gia >= 0),
    thanh_tien decimal(18,2) not null check (thanh_tien >= 0),

    constraint fk_hdct_hoa_don
        foreign key (id_hoa_don) references hoa_don(id),

    constraint fk_hdct_spct
        foreign key (id_san_pham_chi_tiet) references san_pham_chi_tiet(id)
)
go

-- =========================
-- 19. phuong_thuc_thanh_toan
-- =========================
create table phuong_thuc_thanh_toan (
    id int identity(1,1) primary key,

    ma_phuong_thuc varchar(20) not null unique,
    ten_phuong_thuc nvarchar(100) not null,

    trang_thai bit default 1
)
go

-- =========================
-- 20. thanh_toan
-- =========================
create table thanh_toan (
    id int identity(1,1) primary key,

    id_hoa_don int not null,
    id_phuong_thuc_thanh_toan int not null,

    ma_giao_dich varchar(100),

    so_tien decimal(18,2) not null check (so_tien >= 0),

    trang_thai varchar(30)
        check (trang_thai in (
            'cho_thanh_toan',
            'da_thanh_toan',
            'that_bai',
            'hoan_tien'
        )),

    ngay_thanh_toan datetime,

    constraint fk_thanh_toan_hoa_don
        foreign key (id_hoa_don) references hoa_don(id),

    constraint fk_thanh_toan_phuong_thuc
        foreign key (id_phuong_thuc_thanh_toan)
        references phuong_thuc_thanh_toan(id)
)
go

-- =========================
-- 21. hoa_don_voucher
-- =========================
create table hoa_don_voucher (
    id int identity(1,1) primary key,

    id_hoa_don int not null,
    id_voucher int not null,

    so_tien_giam decimal(18,2) not null check (so_tien_giam >= 0),

    constraint fk_hdv_hoa_don
        foreign key (id_hoa_don) references hoa_don(id),

    constraint fk_hdv_voucher
        foreign key (id_voucher) references voucher(id)
)
go

-- =========================
-- 22. dot_giam_gia
-- =========================
create table dot_giam_gia (
    id int identity(1,1) primary key,

    ma_dot_giam_gia varchar(30) not null unique,
    ten_dot_giam_gia nvarchar(200) not null,

    loai_giam_gia varchar(20) not null
        check (loai_giam_gia in ('phan_tram', 'tien_mat')),

    gia_tri_giam decimal(18,2) not null check (gia_tri_giam >= 0),
    gia_tri_giam_toi_da decimal(18,2),

    ngay_bat_dau datetime not null,
    ngay_ket_thuc datetime not null,

    mo_ta nvarchar(max),

    ngay_tao datetime default getdate(),
    ngay_cap_nhat datetime default getdate(),

    trang_thai bit default 1
)
go

-- =========================
-- 23. san_pham_giam_gia
-- =========================
create table san_pham_giam_gia (
    id int identity(1,1) primary key,

    id_dot_giam_gia int not null,
    id_san_pham_chi_tiet int not null,

    so_tien_giam decimal(18,2) default 0 check (so_tien_giam >= 0),

    constraint fk_spgg_dot_giam_gia
        foreign key (id_dot_giam_gia) references dot_giam_gia(id),

    constraint fk_spgg_spct
        foreign key (id_san_pham_chi_tiet)
        references san_pham_chi_tiet(id)
)
go
-- =========================
-- 24. dia_chi_giao_hang
-- =========================
create table dia_chi_giao_hang (
    id int identity(1,1) primary key,

    id_khach_hang int not null,

    ten_nguoi_nhan nvarchar(100) not null,
    so_dien_thoai varchar(15) not null,

    tinh_thanh nvarchar(100),
    quan_huyen nvarchar(100),
    phuong_xa nvarchar(100),

    dia_chi_cu_the nvarchar(500) not null,

    mac_dinh bit default 0,
    trang_thai bit default 1,

    constraint fk_dia_chi_giao_hang_khach_hang
        foreign key (id_khach_hang) references khach_hang(id)
)
go

-- =========================
-- 1. vai_tro
-- =========================
insert into vai_tro (ma_vai_tro, ten_vai_tro, trang_thai)
values
('admin', N'quản trị viên', 1),
('nhan_vien', N'nhân viên', 1),
('khach_hang', N'khách hàng', 1)
go


-- =========================
-- 2. tai_khoan
-- =========================
insert into tai_khoan (
    id_vai_tro,
    ten_tai_khoan,
    email,
    so_dien_thoai,
    mat_khau,
    trang_thai
)
values
-- admin
(1, 'admin01', 'admin01@gmail.com', '0900000001', '123456', 1),

-- nhân viên
(2, 'nhanvien01', 'nv01@gmail.com', '0900000002', '123456', 1),
(2, 'nhanvien02', 'nv02@gmail.com', '0900000003', '123456', 1),

-- khách hàng
(3, 'khachhang01', 'kh01@gmail.com', '0900000004', '123456', 1),
(3, 'khachhang02', 'kh02@gmail.com', '0900000005', '123456', 1),
(3, 'khachhang03', 'kh03@gmail.com', '0900000006', '123456', 1)
go


-- =========================
-- 3. khach_hang
-- id_tai_khoan = 4,5,6
-- =========================
insert into khach_hang (
    id_tai_khoan,
    ma_khach_hang,
    ho_ten,
    ngay_sinh,
    gioi_tinh,
    anh,
    trang_thai
)
values
(4, 'kh001', N'nguyễn văn an', '2000-05-12', 1, 'an.jpg', 1),
(5, 'kh002', N'trần thị bình', '1998-09-20', 0, 'binh.jpg', 1),
(6, 'kh003', N'lê hoàng cường', '2002-01-15', 1, 'cuong.jpg', 1)
go


-- =========================
-- 4. dia_chi_khach_hang
-- =========================
insert into dia_chi_khach_hang (
    id_khach_hang,
    ma_dia_chi,
    so_dien_thoai,
    thanh_pho,
    quan,
    phuong,
    dia_chi_cu_the,
    mac_dinh,
    trang_thai
)
values
(1, 'dc001', '0900000004', N'hà nội', N'cầu giấy', N'dịch vọng', N'số 10 ngõ 20', 1, 1),
(2, 'dc002', '0900000005', N'hồ chí minh', N'gò vấp', N'phường 5', N'số 25 đường quang trung', 1, 1),
(3, 'dc003', '0900000006', N'đà nẵng', N'hải châu', N'thạch thang', N'số 8 đường trần phú', 1, 1)
go


-- =========================
-- 5. nhan_vien
-- id_tai_khoan = 2,3
-- =========================
insert into nhan_vien (
    id_tai_khoan,
    ma_nhan_vien,
    ho_ten,
    ngay_sinh,
    dia_chi,
    gioi_tinh,
    can_cuoc_cong_dan,
    anh,
    trang_thai
)
values
(2, 'nv001', N'phạm văn nam', '1995-03-10', N'hà nội', 1, '001122334455', 'nam.jpg', 1),
(3, 'nv002', N'nguyễn thị hoa', '1997-07-21', N'hồ chí minh', 0, '001122334456', 'hoa.jpg', 1)
go


-- =========================
-- 6. dia_chi_giao_hang
-- =========================
insert into dia_chi_giao_hang (
    id_khach_hang,
    ten_nguoi_nhan,
    so_dien_thoai,
    tinh_thanh,
    quan_huyen,
    phuong_xa,
    dia_chi_cu_the,
    mac_dinh,
    trang_thai
)
values
(1, N'nguyễn văn an', '0900000004', N'hà nội', N'cầu giấy', N'dịch vọng', N'số 10 ngõ 20', 1, 1),
(2, N'trần thị bình', '0900000005', N'hồ chí minh', N'gò vấp', N'phường 5', N'số 25 đường quang trung', 1, 1),
(3, N'lê hoàng cường', '0900000006', N'đà nẵng', N'hải châu', N'thạch thang', N'số 8 đường trần phú', 1, 1)
go
-- =========================
-- 7. danh_muc
-- =========================
insert into danh_muc (ma_danh_muc, ten_danh_muc, trang_thai)
values
('dm001', N'áo thun', 1),
('dm002', N'quần jean', 1),
('dm003', N'áo sơ mi', 1)
go


-- =========================
-- 8. thuong_hieu
-- =========================
insert into thuong_hieu (ma_thuong_hieu, ten_thuong_hieu, trang_thai)
values
('th001', 'nike', 1),
('th002', 'adidas', 1),
('th003', 'uniqlo', 1)
go


-- =========================
-- 9. chat_lieu
-- =========================
insert into chat_lieu (ma_chat_lieu, ten_chat_lieu, trang_thai)
values
('cl001', N'cotton', 1),
('cl002', N'jean', 1),
('cl003', N'kate', 1)
go


-- =========================
-- 10. mau_sac
-- =========================
insert into mau_sac (ma_mau_sac, ten_mau_sac, trang_thai)
values
('ms001', N'đen', 1),
('ms002', N'trắng', 1),
('ms003', N'xanh', 1)
go


-- =========================
-- 11. kich_thuoc
-- =========================
insert into kich_thuoc (ma_kich_thuoc, ten_kich_thuoc, trang_thai)
values
('kt001', 's', 1),
('kt002', 'm', 1),
('kt003', 'l', 1)
go


-- =========================
-- 12. san_pham
-- id_nhan_vien = 1,2
-- =========================
insert into san_pham (
    id_danh_muc,
    id_thuong_hieu,
    id_chat_lieu,
    ma_san_pham,
    ten_san_pham,
    mo_ta,
    id_nhan_vien_tao,
    id_nhan_vien_cap_nhat,
    trang_thai
)
values
(1, 1, 1, 'sp001', N'áo thun nike basic', N'áo thun cotton mềm mại', 1, 1, 1),
(2, 2, 2, 'sp002', N'quần jean adidas slimfit', N'quần jean co giãn', 1, 2, 1),
(3, 3, 3, 'sp003', N'áo sơ mi uniqlo', N'áo sơ mi công sở', 2, 2, 1)
go


-- =========================
-- 13. san_pham_chi_tiet
-- =========================
insert into san_pham_chi_tiet (
    id_san_pham,
    id_mau_sac,
    id_kich_thuoc,
    ma_san_pham_chi_tiet,
    ten_san_pham_chi_tiet,
    gia_nhap,
    gia_goc,
    gia_ban,
    so_luong_ton,
    trang_thai
)
values
-- áo thun nike
(1, 1, 1, 'spct001', N'áo thun nike basic đen size s', 100000, 180000, 150000, 50, 1),
(1, 2, 2, 'spct002', N'áo thun nike basic trắng size m', 100000, 180000, 150000, 40, 1),

-- quần jean adidas
(2, 3, 2, 'spct003', N'quần jean adidas xanh size m', 200000, 350000, 300000, 30, 1),
(2, 1, 3, 'spct004', N'quần jean adidas đen size l', 200000, 350000, 300000, 25, 1),

-- áo sơ mi uniqlo
(3, 2, 1, 'spct005', N'áo sơ mi uniqlo trắng size s', 150000, 280000, 250000, 20, 1),
(3, 3, 3, 'spct006', N'áo sơ mi uniqlo xanh size l', 150000, 280000, 250000, 15, 1)
go


-- =========================
-- 14. hinh_anh
-- =========================
insert into hinh_anh (
    id_san_pham_chi_tiet,
    ten_anh,
    link,
    dinh_dang,
    la_anh_chinh,
    trang_thai
)
values
(1, 'ao_nike_den.jpg', '/images/ao_nike_den.jpg', 'jpg', 1, 1),
(2, 'ao_nike_trang.jpg', '/images/ao_nike_trang.jpg', 'jpg', 1, 1),
(3, 'quan_adidas_xanh.jpg', '/images/quan_adidas_xanh.jpg', 'jpg', 1, 1),
(4, 'quan_adidas_den.jpg', '/images/quan_adidas_den.jpg', 'jpg', 1, 1),
(5, 'somi_uniqlo_trang.jpg', '/images/somi_uniqlo_trang.jpg', 'jpg', 1, 1),
(6, 'somi_uniqlo_xanh.jpg', '/images/somi_uniqlo_xanh.jpg', 'jpg', 1, 1)
go


-- =========================
-- 15. gio_hang
-- =========================
insert into gio_hang (
    id_khach_hang,
    trang_thai
)
values
(1, 1),
(2, 1),
(3, 1)
go


-- =========================
-- 16. gio_hang_chi_tiet
-- =========================
insert into gio_hang_chi_tiet (
    id_gio_hang,
    id_san_pham_chi_tiet,
    so_luong
)
values
(1, 1, 2),
(1, 3, 1),
(2, 2, 1),
(3, 5, 3)
go


-- =========================
-- 17. voucher
-- =========================
insert into voucher (
    ma_voucher,
    ten_voucher,
    loai_giam_gia,
    gia_tri_giam,
    gia_tri_don_hang_toi_thieu,
    gia_tri_giam_toi_da,
    so_luong,
    so_luong_da_dung,
    ngay_bat_dau,
    ngay_ket_thuc,
    mo_ta,
    trang_thai
)
values
(
    'vc001',
    N'giảm 10 phần trăm',
    'phan_tram',
    10,
    500000,
    100000,
    100,
    5,
    '2026-01-01',
    '2026-12-31',
    N'áp dụng đơn từ 500k',
    1
),
(
    'vc002',
    N'giảm 50k',
    'tien_mat',
    50000,
    300000,
    null,
    50,
    10,
    '2026-01-01',
    '2026-12-31',
    N'áp dụng đơn từ 300k',
    1
)
go


-- =========================
-- 18. hoa_don
-- =========================
insert into hoa_don (
    id_khach_hang,
    id_nhan_vien,
    ma_hoa_don,

    tong_tien_hang,
    tong_giam_gia,
    phi_van_chuyen,
    tong_thanh_toan,

    ten_nguoi_nhan,
    so_dien_thoai_nguoi_nhan,
    dia_chi_giao_hang,

    loai_hoa_don,
    trang_thai,
    ghi_chu
)
values
(
    1, 1, 'hd001',
    600000, 50000, 30000, 580000,
    N'nguyễn văn an',
    '0900000004',
    N'hà nội - cầu giấy',
    'online',
    'da_giao',
    N'giao thành công'
),
(
    2, 2, 'hd002',
    300000, 0, 0, 300000,
    N'trần thị bình',
    '0900000005',
    N'hồ chí minh - gò vấp',
    'tai_quay',
    'da_giao',
    N'mua tại cửa hàng'
)
go


-- =========================
-- 19. hoa_don_chi_tiet
-- =========================
insert into hoa_don_chi_tiet (
    id_hoa_don,
    id_san_pham_chi_tiet,
    so_luong,
    don_gia,
    thanh_tien
)
values
(1, 1, 2, 150000, 300000),
(1, 3, 1, 300000, 300000),
(2, 4, 1, 300000, 300000)
go


-- =========================
-- 20. phuong_thuc_thanh_toan
-- =========================
insert into phuong_thuc_thanh_toan (
    ma_phuong_thuc,
    ten_phuong_thuc,
    trang_thai
)
values
('pt001', N'tiền mặt', 1),
('pt002', N'chuyển khoản', 1),
('pt003', N'ví điện tử', 1)
go


-- =========================
-- 21. thanh_toan
-- =========================
insert into thanh_toan (
    id_hoa_don,
    id_phuong_thuc_thanh_toan,
    ma_giao_dich,
    so_tien,
    trang_thai,
    ngay_thanh_toan
)
values
(1, 2, 'gd001', 580000, 'da_thanh_toan', getdate()),
(2, 1, 'gd002', 300000, 'da_thanh_toan', getdate())
go


-- =========================
-- 22. hoa_don_voucher
-- =========================
insert into hoa_don_voucher (
    id_hoa_don,
    id_voucher,
    so_tien_giam
)
values
(1, 2, 50000)
go
-- 23. dot_giam_gia
-- =========================
insert into dot_giam_gia (
    ma_dot_giam_gia,
    ten_dot_giam_gia,
    loai_giam_gia,
    gia_tri_giam,
    gia_tri_giam_toi_da,
    ngay_bat_dau,
    ngay_ket_thuc,
    mo_ta,
    trang_thai
)
values
(
    'dgg001',
    N'khuyến mãi hè 2026',
    'phan_tram',
    15,
    100000,
    '2026-06-01',
    '2026-08-31',
    N'giảm giá mùa hè',
    1
),
(
    'dgg002',
    N'xả kho cuối năm',
    'tien_mat',
    50000,
    null,
    '2026-11-01',
    '2026-12-31',
    N'giảm giá cuối năm',
    1
)
go


-- =========================
-- 24. san_pham_giam_gia
-- =========================
insert into san_pham_giam_gia (
    id_dot_giam_gia,
    id_san_pham_chi_tiet,
    so_tien_giam
)
values
(1, 1, 22500),   -- 15% của 150000
(1, 3, 45000),   -- 15% của 300000
(2, 5, 50000)
go

-- =========================
-- 25. ca_lam_viec
-- Bổ sung để đồng bộ với module CaLamViec trong code hiện tại
-- =========================
create table ca_lam_viec (
    id int identity(1,1) primary key,
    ma_ca nvarchar(50) not null unique,
    ten_ca nvarchar(100) not null,
    gio_bat_dau time not null,
    gio_ket_thuc time not null,
    so_gio int not null,
    mo_ta nvarchar(255),
    ngay_tao datetime default getdate(),
    nguoi_tao nvarchar(100),
    trang_thai int default 1
)
go

insert into ca_lam_viec (ma_ca, ten_ca, gio_bat_dau, gio_ket_thuc, so_gio, mo_ta, nguoi_tao, trang_thai)
values
('CA001', N'Ca sáng', '08:00', '12:00', 4, N'Ca làm buổi sáng', N'admin', 1),
('CA002', N'Ca chiều', '13:00', '17:00', 4, N'Ca làm buổi chiều', N'admin', 1),
('CA003', N'Ca tối', '18:00', '22:00', 4, N'Ca làm buổi tối', N'admin', 1)
go
