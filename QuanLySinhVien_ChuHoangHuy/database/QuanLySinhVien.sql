CREATE DATABASE QuanLySinhVien;
GO

USE QuanLySinhVien;
GO

-- 1. Tạo bảng SinhVien
CREATE TABLE SinhVien (
    MaSV VARCHAR(15) NOT NULL,
    HoTen NVARCHAR(100) NOT NULL,
    NgaySinh DATE NOT NULL,
    GioiTinh NVARCHAR(10) NOT NULL,
    Lop VARCHAR(20) NOT NULL,
    QueQuan NVARCHAR(100) NULL,
    SoDienThoai VARCHAR(15) NULL,
    CONSTRAINT PK_SinhVien PRIMARY KEY (MaSV),
    CONSTRAINT CK_SinhVien_GioiTinh CHECK (GioiTinh IN (N'Nam', N'Nữ'))
);

-- 2. Tạo bảng HocPhan
CREATE TABLE HocPhan (
    MaHP VARCHAR(15) NOT NULL,
    TenHP NVARCHAR(100) NOT NULL,
    SoTinChi INT NOT NULL,
    SoTiet INT NOT NULL,
    CONSTRAINT PK_HocPhan PRIMARY KEY (MaHP),
    CONSTRAINT UQ_HocPhan_TenHP UNIQUE (TenHP),
    CONSTRAINT CK_HocPhan_TinChi CHECK (SoTinChi > 0),
    CONSTRAINT CK_HocPhan_SoTiet CHECK (SoTiet > 0)
);

-- 3. Tạo bảng KetQua
CREATE TABLE KetQua (
    MaSV VARCHAR(15) NOT NULL,
    MaHP VARCHAR(15) NOT NULL,
    HocKy INT NOT NULL,
    DiemQuaTrinh FLOAT NOT NULL,
    DiemThi FLOAT NOT NULL,
    DiemTongKet FLOAT NOT NULL,
    CONSTRAINT PK_KetQua PRIMARY KEY (MaSV, MaHP, HocKy),
    CONSTRAINT CK_KetQua_HocKy CHECK (HocKy BETWEEN 1 AND 3),
    CONSTRAINT CK_KetQua_DiemQT CHECK (DiemQuaTrinh BETWEEN 0 AND 10),
    CONSTRAINT CK_KetQua_DiemThi CHECK (DiemThi BETWEEN 0 AND 10),
    CONSTRAINT CK_KetQua_DiemTK CHECK (DiemTongKet BETWEEN 0 AND 10),
    CONSTRAINT FK_KetQua_SinhVien FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV),
    CONSTRAINT FK_KetQua_HocPhan FOREIGN KEY (MaHP) REFERENCES HocPhan(MaHP)
);
GO

INSERT INTO SinhVien (MaSV, HoTen, NgaySinh, GioiTinh, Lop, QueQuan, SoDienThoai) VALUES
('SV101', N'Phạm Minh Tuấn', '2007-03-12', N'Nam', 'TH30.23', N'Hải Phòng', '0904112233'),
('SV102', N'Đỗ Ngọc Lan', '2007-08-25', N'Nữ', 'TH30.23', N'Nam Định', '0905223344');

INSERT INTO HocPhan (MaHP, TenHP, SoTinChi, SoTiet) VALUES
('HP01', N'Lập trình Java', 3, 45),
('HP02', N'Cơ sở dữ liệu', 3, 45);

INSERT INTO KetQua (MaSV, MaHP, HocKy, DiemQuaTrinh, DiemThi, DiemTongKet) VALUES
('SV101', 'HP01', 1, 8.5, 8.0, 8.2),
('SV101', 'HP02', 1, 9.0, 8.5, 8.7),
('SV102', 'HP01', 1, 8.0, 8.5, 8.3);
GO
