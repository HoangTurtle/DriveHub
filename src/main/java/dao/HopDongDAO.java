package dao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.HopDong;
import model.TaiKhoan;
import model.Xe;
import service.TinhTienThue;
import util.DBConnection;
import util.DinhDang;

public final class HopDongDAO {
    private static final String CHI_TIET = """
            SELECT h.*, x.TenXe, x.HangXe, x.BienSo, k.HoTen, k.CCCD, k.SoDienThoai, k.DiaChi, k.SoGiayPhepLaiXe,
                t.NgayTraThucTe,t.NgayThanhToan,t.SoNgayThue,t.SoNgayQuaHan,t.TienThue,t.TyLeQuaHan,
                t.PhiQuaHan,t.PhuPhi,t.TongTien
            FROM dbo.HopDong h JOIN dbo.Xe x ON x.MaXe=h.MaXe JOIN dbo.KhachHang k ON k.MaKhachHang=h.MaKhachHang
            LEFT JOIN dbo.ThanhToan t ON t.MaHopDong=h.MaHopDong
            """;

    public record Loc(String tuKhoa, HopDong.TrangThai trangThai, LocalDate tu, LocalDate den,
                      Integer xe, Integer khach) {}

    public List<HopDong> tim(TaiKhoan phien, Loc loc) throws SQLException {
        StringBuilder sql = new StringBuilder(CHI_TIET).append("""
                WHERE (k.HoTen LIKE ? ESCAPE '!' OR x.BienSo LIKE ? ESCAPE '!' OR x.TenXe LIKE ? ESCAPE '!'
                    OR x.HangXe LIKE ? ESCAPE '!' OR CONVERT(nvarchar(11),h.MaHopDong) LIKE ? ESCAPE '!'
                    OR CONCAT(N'HĐ-', FORMAT(h.MaHopDong,'0000')) LIKE ? ESCAPE '!')
                """);
        List<Object> them = new ArrayList<>();
        themDieuKien(sql, them, " AND h.TrangThai=?", loc.trangThai() == null ? null : loc.trangThai().ma());
        themDieuKien(sql, them, " AND h.NgayTraDuKien>?", loc.tu());
        themDieuKien(sql, them, " AND h.NgayNhan<=?", loc.den());
        themDieuKien(sql, them, " AND h.MaXe=?", loc.xe());
        themDieuKien(sql, them, " AND h.MaKhachHang=?", loc.khach());
        sql.append(" ORDER BY h.NgayTao DESC,h.MaHopDong DESC");

        try (Connection cn = DBConnection.moKetNoi()) {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            try (PreparedStatement s = cn.prepareStatement(sql.toString())) {
                String mau = TimKiemSQL.chua(loc.tuKhoa());
                for (int i = 1; i <= 6; i++) s.setNString(i, mau);
                for (int i = 0; i < them.size(); i++) s.setObject(7 + i, them.get(i));
                List<HopDong> ds = new ArrayList<>();
                try (ResultSet r = s.executeQuery()) {
                    while (r.next()) ds.add(doc(r));
                }
                return ds;
            }
        }
    }

    public HopDong lay(TaiKhoan phien, int ma) throws SQLException {
        try (Connection cn = DBConnection.moKetNoi()) {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            return lay(cn, ma);
        }
    }

    public int dat(TaiKhoan phien, int maXe, int khach, LocalDate nhan, LocalDate tra, BigDecimal coc,
            String ghiChu, BigDecimal donGiaDaXem) throws SQLException {
        long soNgay = TinhTienThue.kiemTraLich(nhan, tra);
        if (donGiaDaXem.multiply(BigDecimal.valueOf(soNgay)).compareTo(TinhTienThue.TIEN_TOI_DA) > 0) {
            throw new IllegalArgumentException("Tiền thuê dự kiến vượt mức cho phép.");
        }
        if (coc.signum() < 0 || coc.scale() > 2 || coc.precision() - coc.scale() > 13 || ghiChu.length() > 500) {
            throw new IllegalArgumentException("Tiền cọc hoặc ghi chú không hợp lệ.");
        }
        return DBConnection.trongGiaoDich(cn -> {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            Xe xe = XeDAO.khoaXe(cn, maXe);
            if (xe.trangThai() == Xe.TrangThai.BAO_DUONG || xe.trangThai() == Xe.TrangThai.NGUNG) {
                throw new IllegalArgumentException("Xe đang bảo dưỡng hoặc đã ngừng hoạt động.");
            }
            if (xe.trangThai() == Xe.TrangThai.DANG_THUE && !XeDAO.dangCoHopDongThue(cn, maXe)) {
                throw new IllegalArgumentException("Xe đang thuê chưa có hợp đồng để xác định lịch trả.");
            }
            if (xe.giaThueNgay().compareTo(donGiaDaXem) != 0) {
                throw new IllegalArgumentException("Đơn giá đã thay đổi. Hãy chọn lại xe và kiểm tra chi phí.");
            }
            try (PreparedStatement s = cn.prepareStatement("""
                    SELECT 1 FROM dbo.HopDong WHERE MaXe=? AND TrangThai IN (0,1)
                        AND ? < NgayTraDuKien AND ? > NgayNhan
                    """)) {
                s.setInt(1, maXe);
                s.setObject(2, nhan);
                s.setObject(3, tra);
                try (ResultSet r = s.executeQuery()) {
                    if (r.next()) throw new IllegalArgumentException("Xe đã có hợp đồng trùng trong khoảng thời gian này.");
                }
            }
            try (PreparedStatement s = cn.prepareStatement("""
                    INSERT dbo.HopDong (MaXe,MaKhachHang,NguoiTao,LoaiXe,NgayNhan,NgayTraDuKien,DonGia,TienCoc,GhiChu)
                    OUTPUT inserted.MaHopDong VALUES (?,?,?,?,?,?,?,?,?)
                    """)) {
                s.setInt(1, maXe);
                s.setInt(2, khach);
                s.setInt(3, phien.ma());
                s.setNString(4, xe.loai().toString());
                s.setObject(5, nhan);
                s.setObject(6, tra);
                s.setBigDecimal(7, xe.giaThueNgay());
                s.setBigDecimal(8, coc);
                s.setNString(9, ghiChu);
                try (ResultSet r = s.executeQuery()) {
                    r.next();
                    return r.getInt(1);
                }
            }
        });
    }

    public void banGiao(TaiKhoan phien, int ma, LocalDate ngay) throws SQLException {
        DBConnection.trongGiaoDich(cn -> {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            Xe xe = khoaXeTheoHopDong(cn, ma);
            HopDong h = lay(cn, ma);
            canDangDat(h);
            if (ngay.isBefore(h.nhan()) || !ngay.isBefore(h.duKien()) || ngay.isAfter(DinhDang.homNay())) {
                throw new IllegalArgumentException("Chỉ bàn giao trong thời gian đã đặt và chậm nhất là hôm nay.");
            }
            if (xe.trangThai() != Xe.TrangThai.SAN_SANG || XeDAO.dangCoHopDongThue(cn, xe.ma())) {
                throw new IllegalArgumentException("Xe chưa sẵn sàng. Hãy trả xe của hợp đồng trước hoặc cập nhật tình trạng bảo dưỡng.");
            }
            try (PreparedStatement s = cn.prepareStatement(
                    "UPDATE dbo.HopDong SET TrangThai=1,NgayNhanThucTe=? WHERE MaHopDong=?")) {
                s.setObject(1, ngay);
                s.setInt(2, ma);
                s.executeUpdate();
            }
            XeDAO.chuyenTrangThai(cn, xe.ma(), Xe.TrangThai.DANG_THUE);
            return null;
        });
    }

    public void huy(TaiKhoan phien, int ma) throws SQLException {
        DBConnection.trongGiaoDich(cn -> {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            khoaXeTheoHopDong(cn, ma);
            canDangDat(lay(cn, ma));
            try (PreparedStatement s = cn.prepareStatement(
                    "UPDATE dbo.HopDong SET TrangThai=3,NgayHuy=SYSDATETIME(),TienHoanCoc=TienCoc WHERE MaHopDong=?")) {
                s.setInt(1, ma);
                s.executeUpdate();
            }
            return null;
        });
    }

    public HopDong.ChiPhi traXe(TaiKhoan phien, int ma, LocalDate tra, BigDecimal phuPhi,
            BigDecimal tyLeDaXem, BigDecimal tongDaXem, boolean baoDuong) throws SQLException {
        return DBConnection.trongGiaoDich(cn -> {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            Xe xe = khoaXeTheoHopDong(cn, ma);
            HopDong h = lay(cn, ma);
            HopDong.ChiPhi phi = TinhTienThue.tinh(h, tra, phuPhi, CauHinhDAO.doc(cn).tyLeQuaHan());
            if (phi.tyLe().compareTo(tyLeDaXem) != 0 || phi.tongTien().compareTo(tongDaXem) != 0) {
                throw new IllegalArgumentException("Chi phí đã thay đổi. Hãy tính lại trước khi thanh toán.");
            }
            try (PreparedStatement s = cn.prepareStatement("""
                    INSERT dbo.ThanhToan (MaHopDong,NguoiThu,NgayTraThucTe,SoNgayThue,SoNgayQuaHan,TienThue,
                                         TyLeQuaHan,PhiQuaHan,PhuPhi,TongTien) VALUES (?,?,?,?,?,?,?,?,?,?)
                    """)) {
                s.setInt(1, ma);
                s.setInt(2, phien.ma());
                s.setObject(3, tra);
                s.setInt(4, phi.soNgay());
                s.setInt(5, phi.ngayQuaHan());
                s.setBigDecimal(6, phi.tienThue());
                s.setBigDecimal(7, phi.tyLe());
                s.setBigDecimal(8, phi.phiQuaHan());
                s.setBigDecimal(9, phi.phuPhi());
                s.setBigDecimal(10, phi.tongTien());
                s.executeUpdate();
            }
            try (PreparedStatement s = cn.prepareStatement("UPDATE dbo.HopDong SET TrangThai=2 WHERE MaHopDong=?")) {
                s.setInt(1, ma);
                s.executeUpdate();
            }
            XeDAO.chuyenTrangThai(cn, xe.ma(), baoDuong ? Xe.TrangThai.BAO_DUONG : Xe.TrangThai.SAN_SANG);
            return phi;
        });
    }

    private static void canDangDat(HopDong h) {
        if (h.trangThai() != HopDong.TrangThai.DA_DAT) {
            throw new IllegalArgumentException("Chỉ hợp đồng đã đặt mới được bàn giao hoặc hủy.");
        }
    }

    private static Xe khoaXeTheoHopDong(Connection cn, int ma) throws SQLException {
        int maXe;
        try (PreparedStatement s = cn.prepareStatement("SELECT MaXe FROM dbo.HopDong WHERE MaHopDong=?")) {
            s.setInt(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Không tìm thấy hợp đồng.");
                maXe = r.getInt(1);
            }
        }
        return XeDAO.khoaXe(cn, maXe);
    }

    private static HopDong lay(Connection cn, int ma) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement(CHI_TIET + " WHERE h.MaHopDong=?")) {
            s.setInt(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Không tìm thấy hợp đồng.");
                return doc(r);
            }
        }
    }

    private static void themDieuKien(StringBuilder sql, List<Object> thamSo, String dieuKien, Object giaTri) {
        if (giaTri != null) {
            sql.append(dieuKien);
            thamSo.add(giaTri);
        }
    }

    private static HopDong doc(ResultSet r) throws SQLException {
        BigDecimal coc = r.getBigDecimal("TienCoc");
        LocalDate ngayTra = ngay(r, "NgayTraThucTe");
        HopDong.ThanhToan tt = null;
        if (ngayTra != null) {
            var chiPhi = new HopDong.ChiPhi(r.getInt("SoNgayThue"), r.getInt("SoNgayQuaHan"), r.getBigDecimal("TienThue"),
                    r.getBigDecimal("TyLeQuaHan"), r.getBigDecimal("PhiQuaHan"), r.getBigDecimal("PhuPhi"),
                    r.getBigDecimal("TongTien"), coc);
            tt = new HopDong.ThanhToan(ngayTra, gio(r, "NgayThanhToan"), chiPhi);
        }
        return new HopDong(r.getInt("MaHopDong"),r.getInt("MaXe"),r.getInt("MaKhachHang"),
                r.getNString("HangXe") + " " + r.getNString("TenXe"),r.getNString("BienSo"),Xe.Loai.tuNhan(r.getNString("LoaiXe")),
                r.getNString("HoTen"),r.getNString("CCCD"),r.getNString("SoDienThoai"),r.getNString("DiaChi"),r.getNString("SoGiayPhepLaiXe"),
                ngay(r,"NgayNhan"),ngay(r,"NgayTraDuKien"),ngay(r,"NgayNhanThucTe"),r.getBigDecimal("DonGia"),coc,
                r.getNString("GhiChu"),HopDong.TrangThai.tuMa(r.getInt("TrangThai")),gio(r,"NgayTao"),gio(r,"NgayHuy"),
                r.getBigDecimal("TienHoanCoc"),tt);
    }

    private static LocalDate ngay(ResultSet r, String cot) throws SQLException {
        Date value = r.getDate(cot);
        return value == null ? null : value.toLocalDate();
    }

    private static LocalDateTime gio(ResultSet r, String cot) throws SQLException {
        Timestamp value = r.getTimestamp(cot);
        return value == null ? null : value.toLocalDateTime();
    }
}
