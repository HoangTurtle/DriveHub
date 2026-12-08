-- Chạy toàn bộ file bằng F5 trong SSMS, ở chế độ truy vấn SQL thông thường.
-- Chỉ khởi tạo database mới. Toàn bộ bản ghi trong file là dữ liệu minh họa.
USE [master];
GO
DROP TABLE IF EXISTS #DriveHubInit;
CREATE TABLE #DriveHubInit (SanSang bit NOT NULL);
IF DB_ID(N'QuanLyThueXe') IS NOT NULL
BEGIN
    PRINT N'QuanLyThueXe đã tồn tại. Bỏ qua việc khởi tạo.';
    RETURN;
END;
EXEC(N'CREATE DATABASE [QuanLyThueXe];');
IF @@ERROR = 0 AND DB_ID(N'QuanLyThueXe') IS NOT NULL
    INSERT #DriveHubInit VALUES (1);
GO
IF NOT EXISTS (SELECT 1 FROM #DriveHubInit)
    RETURN;

USE [QuanLyThueXe];
IF DB_NAME() <> N'QuanLyThueXe'
    THROW 50001, N'Không thể mở database mới.', 1;

SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;

BEGIN TRY
    BEGIN TRANSACTION;

        CREATE TABLE dbo.TaiKhoan (
            MaTaiKhoan INT IDENTITY(1, 1) CONSTRAINT PK_TaiKhoan PRIMARY KEY,
            TenDangNhap NVARCHAR(50) NOT NULL CONSTRAINT UQ_TaiKhoan_TenDangNhap UNIQUE,
            MatKhauBam BINARY(32) NOT NULL,
            Salt BINARY(16) NOT NULL,
            SoVongLap INT NOT NULL CONSTRAINT CK_TaiKhoan_SoVongLap CHECK (SoVongLap >= 600000),
            HoTen nvarchar(100) NULL,
            VaiTro nvarchar(12) NOT NULL CONSTRAINT DF_TaiKhoan_VaiTro DEFAULT N'NHAN_VIEN'
                CONSTRAINT CK_TaiKhoan_VaiTro CHECK (VaiTro IN (N'ADMIN', N'NHAN_VIEN')),
            DaKhoa bit NOT NULL CONSTRAINT DF_TaiKhoan_DaKhoa DEFAULT 0,
            CONSTRAINT CK_TaiKhoan_TenDangNhap CHECK (LEN(TRIM(TenDangNhap)) > 0)
        );

        -- Tài khoản mẫu admin. PBKDF2-HMAC-SHA256, salt 16 byte, kết quả 32 byte.
        INSERT dbo.TaiKhoan (TenDangNhap, MatKhauBam, Salt, SoVongLap, HoTen, VaiTro)
        VALUES (N'admin', 0xd0e291c4f7c6d7dfd1b9fcf13cba395658e82a7f6ccaa66f60c5ec9bc5f1624a,
                0x3a0c3f408480f8efcef9a3b46d655ed7, 600000, N'Quản trị viên', N'ADMIN');

        CREATE TABLE dbo.Xe (
            MaXe INT IDENTITY(1, 1) CONSTRAINT PK_Xe PRIMARY KEY,
            TenXe NVARCHAR(100) NOT NULL,
            BienSo NVARCHAR(20) NOT NULL,
            BienSoChuan AS CONVERT(NVARCHAR(20), UPPER(REPLACE(REPLACE(BienSo, N'-', N''), N'.', N''))) PERSISTED,
            LoaiXe NVARCHAR(12) COLLATE Latin1_General_100_BIN2 NOT NULL,
            HangXe NVARCHAR(50) NOT NULL,
            GiaThueNgay DECIMAL(12, 2) NOT NULL,
            TrangThai NVARCHAR(30) COLLATE Latin1_General_100_BIN2 NOT NULL
                CONSTRAINT DF_Xe_TrangThai DEFAULT N'Sẵn sàng',
            NamSanXuat smallint NULL CONSTRAINT CK_Xe_Nam CHECK (NamSanXuat BETWEEN 1886 AND 2100),
            MauSac nvarchar(40) NULL,
            SoCho tinyint NULL CONSTRAINT CK_Xe_SoCho CHECK (SoCho BETWEEN 1 AND 65),
            GhiChu nvarchar(500) NULL,
            Anh nvarchar(255) NULL,
            CONSTRAINT UQ_Xe_BienSoChuan UNIQUE (BienSoChuan),
            CONSTRAINT CK_Xe_TenXe CHECK (LEN(TRIM(TenXe)) > 0),
            CONSTRAINT CK_Xe_BienSo CHECK (
                REPLACE(REPLACE(BienSo, N'-', N''), N'.', N'') COLLATE Latin1_General_100_BIN2 NOT LIKE N'%[^A-Za-z0-9]%'
                AND BienSo COLLATE Latin1_General_100_BIN2 LIKE N'%[0-9]%'),
            CONSTRAINT CK_Xe_LoaiXe CHECK (LoaiXe IN (N'Ô tô', N'Xe máy')),
            CONSTRAINT CK_Xe_HangXe CHECK (LEN(TRIM(HangXe)) > 0),
            CONSTRAINT CK_Xe_GiaThueNgay CHECK (GiaThueNgay > 0),
            CONSTRAINT CK_Xe_TrangThai_V2 CHECK (TrangThai IN (N'Sẵn sàng', N'Đang thuê', N'Đang bảo dưỡng', N'Ngừng hoạt động'))
        );

        INSERT dbo.Xe (TenXe, BienSo, LoaiXe, HangXe, GiaThueNgay, TrangThai)
        VALUES (N'Vios',       N'51H-237.41',  N'Ô tô',   N'Toyota',  720000, N'Sẵn sàng'),
               (N'Accent',     N'51K-416.28',  N'Ô tô',   N'Hyundai', 690000, N'Đang thuê'),
               (N'CX-5',       N'51L-391.25',  N'Ô tô',   N'Mazda',  1150000, N'Sẵn sàng'),
               (N'Xforce',     N'51M-285.37',  N'Ô tô',   N'Mitsubishi', 950000, N'Đang bảo dưỡng'),
               (N'VF 5',       N'51K-508.62',  N'Ô tô',   N'VinFast', 800000, N'Sẵn sàng'),
               (N'Vision',     N'59A1-201.47', N'Xe máy', N'Honda',   130000, N'Sẵn sàng'),
               (N'Air Blade',  N'59B1-328.16', N'Xe máy', N'Honda',   170000, N'Đang thuê'),
               (N'Janus',      N'59C1-519.23', N'Xe máy', N'Yamaha',  125000, N'Sẵn sàng'),
               (N'Grande',     N'59D1-692.08', N'Xe máy', N'Yamaha',  160000, N'Đang bảo dưỡng'),
               (N'Liberty',    N'59E1-174.32', N'Xe máy', N'Piaggio', 185000, N'Sẵn sàng');

        CREATE TABLE dbo.KhachHang (
            MaKhachHang INT IDENTITY(1, 1) CONSTRAINT PK_KhachHang PRIMARY KEY,
            HoTen NVARCHAR(100) NOT NULL,
            CCCD NVARCHAR(12) NOT NULL CONSTRAINT UQ_KhachHang_CCCD UNIQUE,
            SoDienThoai NVARCHAR(16) NOT NULL,
            DiaChi NVARCHAR(250) NOT NULL,
            SoGiayPhepLaiXe NVARCHAR(25) NOT NULL,
            CONSTRAINT CK_KhachHang_HoTen CHECK (LEN(TRIM(HoTen)) > 0),
            CONSTRAINT CK_KhachHang_CCCD CHECK (
                LEN(CCCD) = 12 AND CCCD COLLATE Latin1_General_100_BIN2 NOT LIKE N'%[^0-9]%'),
            CONSTRAINT CK_KhachHang_SoDienThoai CHECK (
                LEN(REPLACE(SoDienThoai, N'+', N'')) BETWEEN 9 AND 15
                AND REPLACE(SoDienThoai, N'+', N'') COLLATE Latin1_General_100_BIN2 NOT LIKE N'%[^0-9]%'
                AND CHARINDEX(N'+', SoDienThoai, 2) = 0),
            CONSTRAINT CK_KhachHang_DiaChi CHECK (LEN(TRIM(DiaChi)) > 0),
            CONSTRAINT CK_KhachHang_GPLX CHECK (LEN(TRIM(SoGiayPhepLaiXe)) > 0)
        );

        INSERT dbo.KhachHang (HoTen, CCCD, SoDienThoai, DiaChi, SoGiayPhepLaiXe)
        VALUES (N'Khách mẫu 01', N'079200000001', N'0900000001', N'Địa chỉ minh họa 01', N'790000000001'),
               (N'Khách mẫu 02',  N'079200000002', N'0900000002', N'Địa chỉ minh họa 02', N'790000000002'),
               (N'Khách mẫu 03',     N'079200000003', N'0900000003', N'Địa chỉ minh họa 03', N'790000000003'),
               (N'Khách mẫu 04',   N'079200000004', N'0900000004', N'Địa chỉ minh họa 04', N'790000000004'),
               (N'Khách mẫu 05',     N'079200000005', N'0900000005', N'Địa chỉ minh họa 05', N'790000000005');
        CREATE TABLE dbo.CauHinh (
            Ma tinyint CONSTRAINT PK_CauHinh PRIMARY KEY CONSTRAINT CK_CauHinh_Ma CHECK (Ma = 1),
            TenCuaHang nvarchar(120) NOT NULL,
            DiaChi nvarchar(250) NOT NULL,
            SoDienThoai nvarchar(16) NOT NULL,
            TyLeQuaHan decimal(5,2) NOT NULL
                CONSTRAINT CK_CauHinh_TyLe CHECK (TyLeQuaHan BETWEEN 0 AND 100)
        );
        INSERT dbo.CauHinh VALUES (1, N'DriveHub', N'', N'', 50.00);

        CREATE TABLE dbo.HopDong (
            MaHopDong int IDENTITY CONSTRAINT PK_HopDong PRIMARY KEY,
            MaXe int NOT NULL CONSTRAINT FK_HopDong_Xe REFERENCES dbo.Xe(MaXe),
            MaKhachHang int NOT NULL CONSTRAINT FK_HopDong_KhachHang REFERENCES dbo.KhachHang(MaKhachHang),
            NguoiTao int NOT NULL CONSTRAINT FK_HopDong_TaiKhoan REFERENCES dbo.TaiKhoan(MaTaiKhoan),
            LoaiXe nvarchar(12) NOT NULL CONSTRAINT CK_HopDong_Loai CHECK (LoaiXe IN (N'Ô tô', N'Xe máy')),
            NgayNhan date NOT NULL,
            NgayTraDuKien date NOT NULL,
            NgayNhanThucTe date NULL,
            DonGia decimal(12,2) NOT NULL CONSTRAINT CK_HopDong_DonGia CHECK (DonGia > 0),
            TienCoc decimal(19,2) NOT NULL CONSTRAINT CK_HopDong_Coc CHECK (TienCoc >= 0),
            GhiChu nvarchar(500) NOT NULL CONSTRAINT DF_HopDong_GhiChu DEFAULT N'',
            TrangThai tinyint NOT NULL CONSTRAINT DF_HopDong_TrangThai DEFAULT 0,
            NgayTao datetime2(0) NOT NULL CONSTRAINT DF_HopDong_NgayTao DEFAULT SYSDATETIME(),
            NgayHuy datetime2(0) NULL,
            TienHoanCoc decimal(19,2) NOT NULL CONSTRAINT DF_HopDong_HoanCoc DEFAULT 0,
            CONSTRAINT CK_HopDong_Ngay CHECK (NgayNhan < NgayTraDuKien
                AND (NgayNhanThucTe IS NULL OR NgayNhanThucTe >= NgayNhan)),
            CONSTRAINT CK_HopDong_TrangThai CHECK (
                (TrangThai = 0 AND NgayNhanThucTe IS NULL AND NgayHuy IS NULL AND TienHoanCoc = 0) OR
                (TrangThai IN (1, 2) AND NgayNhanThucTe IS NOT NULL AND NgayHuy IS NULL AND TienHoanCoc = 0) OR
                (TrangThai = 3 AND NgayNhanThucTe IS NULL AND NgayHuy IS NOT NULL AND TienHoanCoc = TienCoc))
        );
        CREATE INDEX IX_HopDong_LichXe ON dbo.HopDong (MaXe, TrangThai, NgayNhan, NgayTraDuKien);
        CREATE INDEX IX_HopDong_KhachHang ON dbo.HopDong (MaKhachHang, NgayNhan);
        CREATE UNIQUE INDEX UQ_HopDong_XeDangThue ON dbo.HopDong (MaXe) WHERE TrangThai = 1;

        CREATE TABLE dbo.ThanhToan (
            MaThanhToan int IDENTITY CONSTRAINT PK_ThanhToan PRIMARY KEY,
            MaHopDong int NOT NULL CONSTRAINT UQ_ThanhToan_HopDong UNIQUE
                CONSTRAINT FK_ThanhToan_HopDong REFERENCES dbo.HopDong(MaHopDong),
            NguoiThu int NOT NULL CONSTRAINT FK_ThanhToan_TaiKhoan REFERENCES dbo.TaiKhoan(MaTaiKhoan),
            NgayTraThucTe date NOT NULL,
            NgayThanhToan datetime2(0) NOT NULL CONSTRAINT DF_ThanhToan_Ngay DEFAULT SYSDATETIME(),
            SoNgayThue int NOT NULL,
            SoNgayQuaHan int NOT NULL,
            TienThue decimal(19,2) NOT NULL,
            TyLeQuaHan decimal(5,2) NOT NULL,
            PhiQuaHan decimal(19,2) NOT NULL,
            PhuPhi decimal(19,2) NOT NULL,
            TongTien decimal(19,2) NOT NULL,
            CONSTRAINT CK_ThanhToan_Tien CHECK (SoNgayThue >= 1 AND SoNgayQuaHan >= 0 AND SoNgayQuaHan <= SoNgayThue
                AND TienThue > 0 AND TyLeQuaHan BETWEEN 0 AND 100 AND PhiQuaHan >= 0 AND PhuPhi >= 0
                AND TongTien = TienThue + PhiQuaHan + PhuPhi),
            CONSTRAINT CK_ThanhToan_Ngay CHECK (NgayTraThucTe <= CONVERT(date,NgayThanhToan))
        );
        CREATE INDEX IX_ThanhToan_Ngay ON dbo.ThanhToan (NgayThanhToan) INCLUDE (MaHopDong, TongTien);
        DECLARE @Admin int = (SELECT MaTaiKhoan FROM dbo.TaiKhoan WHERE TenDangNhap = N'admin');
        DECLARE @HomNay date = CONVERT(date, SYSDATETIME());
        DECLARE @Demo TABLE (Bien nvarchar(20), Ten nvarchar(100), Hang nvarchar(50), Loai nvarchar(12),
            CCCD nvarchar(12), Nhan date, Tra date, ThucTe date NULL, TT tinyint, Coc decimal(19,2), PhuPhi decimal(19,2),
            GhiChu nvarchar(100));
        INSERT @Demo VALUES
          (N'51K-416.28', N'Accent', N'Hyundai', N'Ô tô', N'079200000001',
           DATEADD(day,-7,@HomNay), DATEADD(day,-2,@HomNay), NULL, 1, 1000000, 0, N'Mẫu · xe đang thuê, đã quá hạn'),
          (N'59B1-328.16', N'Air Blade', N'Honda', N'Xe máy', N'079200000002',
           DATEADD(day,-2,@HomNay), DATEADD(day,1,@HomNay), NULL, 1, 300000, 0, N'Mẫu · xe đang thuê, sắp đến hạn'),
          (N'51H-237.41', N'Vios', N'Toyota', N'Ô tô', N'079200000003',
           DATEADD(day,1,@HomNay), DATEADD(day,4,@HomNay), NULL, 0, 800000, 0, N'Mẫu · đã giữ lịch'),
          (N'59C1-519.23', N'Janus', N'Yamaha', N'Xe máy', N'079200000004',
           DATEADD(day,3,@HomNay), DATEADD(day,6,@HomNay), NULL, 0, 220000, 0, N'Mẫu · đã giữ lịch'),
          (N'51L-391.25', N'CX-5', N'Mazda', N'Ô tô', N'079200000005',
           DATEADD(day,-9,@HomNay), DATEADD(day,-6,@HomNay), NULL, 3, 1000000, 0, N'Mẫu · đã hủy và hoàn cọc');

        INSERT @Demo
        SELECT N'51L-391.25', N'CX-5', N'Mazda', N'Ô tô', N'079200000005',
            DATEADD(day,-n.SoNgay, m.Ngay), m.Ngay, m.Ngay, 2, 1200000, 150000, N'Mẫu · chuyến ô tô đã thanh toán'
        FROM (VALUES (0,3), (1,5), (2,3), (3,4), (4,2), (5,4)) AS n(Thang,SoNgay)
        CROSS APPLY (VALUES (DATEADD(month,-n.Thang, @HomNay))) AS m(Ngay);

        INSERT @Demo
        SELECT N'59A1-201.47', N'Vision', N'Honda', N'Xe máy', N'079200000004',
            DATEADD(day,-n.SoNgay, m.Ngay), m.Ngay, m.Ngay, 2, 200000, 0, N'Mẫu · chuyến xe máy đã thanh toán'
        FROM (VALUES (0,2), (2,5), (4,3)) AS n(Thang,SoNgay)
        CROSS APPLY (VALUES (DATEADD(month,-n.Thang, @HomNay))) AS m(Ngay);

        DECLARE @DaTao TABLE (Ma int, Bien nvarchar(20), Nhan date, Tra date, TT tinyint, DonGia decimal(12,2));
        DECLARE @MaTao TABLE (Ma int, MaXe int, Nhan date, Tra date, TT tinyint, DonGia decimal(12,2));
        INSERT dbo.HopDong (MaXe,MaKhachHang,NguoiTao,LoaiXe,NgayNhan,NgayTraDuKien,NgayNhanThucTe,DonGia,
                           TienCoc,GhiChu,TrangThai,NgayTao,NgayHuy,TienHoanCoc)
        OUTPUT inserted.MaHopDong, inserted.MaXe, inserted.NgayNhan, inserted.NgayTraDuKien, inserted.TrangThai,
            inserted.DonGia INTO @MaTao
        SELECT x.MaXe,k.MaKhachHang,@Admin,d.Loai,d.Nhan,d.Tra,CASE WHEN d.TT IN (1,2) THEN d.Nhan END,
               x.GiaThueNgay,d.Coc,d.GhiChu,d.TT,
               CASE WHEN d.Nhan > @HomNay THEN @HomNay ELSE d.Nhan END,
               CASE WHEN d.TT = 3 THEN d.Nhan END, CASE WHEN d.TT = 3 THEN d.Coc ELSE 0 END
        FROM @Demo d
        JOIN dbo.Xe x ON x.BienSo=d.Bien AND x.TenXe=d.Ten AND x.HangXe=d.Hang
                     AND x.LoaiXe=d.Loai COLLATE Latin1_General_100_BIN2
        JOIN dbo.KhachHang k ON k.CCCD=d.CCCD
        WHERE d.TT <> 1 OR x.TrangThai=N'Đang thuê';

        INSERT @DaTao SELECT m.Ma,x.BienSo,m.Nhan,m.Tra,m.TT,m.DonGia
        FROM @MaTao m JOIN dbo.Xe x ON x.MaXe=m.MaXe;
        INSERT dbo.ThanhToan (MaHopDong,NguoiThu,NgayTraThucTe,NgayThanhToan,SoNgayThue,SoNgayQuaHan,
                              TienThue,TyLeQuaHan,PhiQuaHan,PhuPhi,TongTien)
        SELECT a.Ma,@Admin,d.ThucTe,d.ThucTe,DATEDIFF(day,a.Nhan,d.ThucTe),0,
               a.DonGia * DATEDIFF(day,a.Nhan,d.ThucTe),50,0,d.PhuPhi,
               a.DonGia * DATEDIFF(day,a.Nhan,d.ThucTe) + d.PhuPhi
        FROM @DaTao a JOIN @Demo d ON d.Bien=a.Bien AND d.Nhan=a.Nhan AND d.Tra=a.Tra AND d.TT=a.TT
        WHERE a.TT=2;

    COMMIT TRANSACTION;
    PRINT N'Đã tạo database DriveHub và dữ liệu mẫu.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
DROP TABLE IF EXISTS #DriveHubInit;
GO
